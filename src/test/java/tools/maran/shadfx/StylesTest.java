package tools.maran.shadfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static tools.maran.shadfx.Wcag.assertReadable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/// Headless tests for the style classes of [Styles].
///
/// @author Marius Hanl
class StylesTest extends ThemedBaseTest {

    @DisplayName("The buttons of a group share the border between them, a selected one's on top, behind a focus ring")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testButtonGroupSharesTheBorders(Corners corners) {
        runOnFxThread(() -> {
            ToggleButton first = new ToggleButton("First");
            ToggleButton selected = new ToggleButton("Selected");
            selected.setSelected(true);
            ToggleButton last = new ToggleButton("Last");
            HBox group = styled(new HBox(first, selected, last), Styles.BUTTON_GROUP);
            render(ColorScheme.LIGHT, new StackPane(group), Theme.of(Palette.of()).withCorners(corners).stylesheets());

            assertEquals(first.getBoundsInParent().getMaxX() - 1, selected.getBoundsInParent().getMinX(), EPS);
            assertEquals(selected.getBoundsInParent().getMaxX() - 1, last.getBoundsInParent().getMinX(), EPS);
            assertTrue(selected.getViewOrder() < first.getViewOrder());
            assertTrue(selected.getViewOrder() < last.getViewOrder());
            // The focus ring of a neighbour stays in front, also of a selected one
            state(first, "focus-visible");
            assertTrue(first.getViewOrder() < selected.getViewOrder());
            first.setSelected(true);
            first.applyCss();
            assertTrue(first.getViewOrder() < selected.getViewOrder());
        });
    }

    @DisplayName("A card has the card color, a border, follows the corners and has a shadow with the effects")
    @ParameterizedTest
    @CsvSource({ "LIGHT, ROUNDED, 14, true", "DARK, SHARP, 0, false" })
    void testCardHasTheCardColorAndABorder(ColorScheme scheme, Corners corners, double corner, boolean effects) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Label label = new Label("Label");
            Label muted = styled(new Label("Muted"), Styles.MUTED);
            VBox card = styled(new VBox(label, muted), Styles.CARD);
            render(scheme, card, Theme.of(Palette.of()).withCorners(corners).withEffects(effects).stylesheets());

            assertEquals(colors.card(), fill(card));
            assertEquals(colors.border(), border(card));
            assertEquals(corner(corner), radius(card), EPS);
            assertEquals(corner(corner), borderRadii(card).getTopLeftHorizontalRadius(), EPS);
            if (effects) {
                DropShadow shadow = (DropShadow) card.getEffect();
                assertEquals(Color.web("#0000001a"), shadow.getColor());
                assertEquals(3, shadow.getRadius());
                assertEquals(1, shadow.getOffsetY());
            } else {
                assertNull(card.getEffect());
            }
            assertReadable(label.getTextFill(), fill(card));
            assertReadable(muted.getTextFill(), fill(card));
        });
    }

    @DisplayName("The card padding follows the spacing preset")
    @ParameterizedTest
    @CsvSource({ "COMPACT, 0.75", "DEFAULT, 1.5", "SPACIOUS, 2.25" })
    void testCardPaddingFollowsTheSpacing(Spacing spacing, double scale) {
        runOnFxThread(() -> {
            Label reference = new Label("Reference");
            VBox card = styled(new VBox(), Styles.CARD);
            render(ColorScheme.LIGHT, new StackPane(reference, card),
                    Theme.of(Palette.of()).withSpacing(spacing).stylesheets());

            double padding = scaled(reference.getFont(), scale);
            assertEquals(padding, card.getPadding().getTop(), EPS);
        });
    }

    @DisplayName("The classes of the application are not styled without the style classes")
    @Test
    void testClassesAreNotStyledWithoutTheUtilities() {
        runOnFxThread(() -> {
            VBox card = styled(new VBox(), Styles.CARD, Styles.P_4);
            // A background and a border to round, as without the card class they come from the application
            card.setBackground(Background.fill(Color.RED));
            card.setBorder(Border.stroke(Color.RED));
            Button first = new Button("First");
            HBox group = styled(new HBox(first, new Button("Last")), Styles.BUTTON_GROUP);
            Button single = new Button("Single");
            render(ColorScheme.LIGHT, new VBox(card, group, single),
                    Theme.of(Palette.of()).withUtilities(false).stylesheets());

            assertEquals(0, radius(card), EPS);
            assertEquals(0, borderRadii(card).getTopLeftHorizontalRadius(), EPS);
            assertEquals(Insets.EMPTY, card.getPadding());
            assertNull(card.getEffect());
            assertEquals(backgroundRadii(single), backgroundRadii(first));
        });
    }

    @DisplayName("A color class on a titled pane or a pane does not color the table headers in it")
    @Test
    void testColorClassOnAContainerDoesNotColorTableHeaders() {
        runOnFxThread(() -> {
            TableView<String> inTitledPane = table("Item");
            TableView<String> inPane = table("Item");
            TableView<String> reference = table("Item");
            render(ColorScheme.LIGHT, new HBox(styled(new TitledPane("Title", inTitledPane), Styles.PRIMARY),
                    styled(new VBox(inPane), Styles.MUTED), reference),
                    Theme.of(Palette.of(Color.ROYALBLUE)).stylesheets());

            for (TableView<String> table : List.of(inTitledPane, inPane)) {
                assertEquals(fills(region(reference, ".column-header")), fills(region(table, ".column-header")));
            }
        });
    }

    @DisplayName("A color class on a graphic has the text color of a primary fill, its own color without a fill")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testColorClassOnAGraphicFollowsTheFill(ColorScheme scheme) {
        runOnFxThread(() -> {
            List<HBox> graphics = Stream.generate(() -> new HBox(styled(new Label("Primary"), Styles.PRIMARY),
                    styled(new Label("Muted"), Styles.MUTED), styled(new Label("Destructive"), Styles.DESTRUCTIVE)))
                    .limit(6)
                    .toList();
            ToggleButton toggleButton = new ToggleButton("Toggle", graphics.get(0));
            toggleButton.setSelected(true);
            Button defaultButton = new Button("Default", graphics.get(1));
            defaultButton.setDefaultButton(true);
            TabPane tabPane = floatingTabPane();
            tabPane.getTabs().getFirst().setGraphic(graphics.get(2));
            MenuBar menuBar = new MenuBar(new Menu("Menu", graphics.get(3)));
            Label custom = styled(new Label("Custom"), Styles.MUTED);
            ContextMenu contextMenu = new ContextMenu(new MenuItem("Item", graphics.get(4)),
                    new CustomMenuItem(custom));
            // A spinner as the graphic of a busy button
            Button busyDefault = new Button("Saving", new ProgressIndicator());
            busyDefault.setDefaultButton(true);
            Button busyPrimary = styled(new Button("Saving", new ProgressIndicator()), Styles.PRIMARY);
            Label outlineGraphic = styled(new Label("Graphic"), Styles.MUTED);
            Button outlineDefault = styled(new Button("Outline", outlineGraphic), Styles.OUTLINE);
            outlineDefault.setDefaultButton(true);
            Button primary = styled(new Button("Primary", graphics.get(5)), Styles.PRIMARY);
            Stage stage = stage(scheme, new VBox(toggleButton, defaultButton, tabPane, menuBar, busyDefault,
                    busyPrimary, outlineDefault, primary));
            state(region(menuBar, ".menu-button"), "hover");
            // A popup of the selected floating tab has the colors of a popup
            contextMenu.show(tabPane.lookup(".tab:selected"), Side.BOTTOM, 0, 0);
            Parent popup = popupRoot(stage);
            state(region(popup, ".menu-item"), "focused");
            // Not filled, so it keeps its color
            state(region(popup, ".custom-menu-item"), "focused");
            assertEquals(Colors.of(scheme).mutedForeground(), custom.getTextFill());

            // An outlined default button has no fill
            assertEquals(Colors.of(scheme).mutedForeground(), outlineGraphic.getTextFill());
            for (Button button : List.of(busyDefault, busyPrimary)) {
                assertEquals(Colors.of(scheme).primaryForeground(), fill(region(button, ".segment")));
            }
            for (HBox graphic : graphics) {
                Set<Paint> fills = graphic.getChildren().stream().map(label -> ((Label) label).getTextFill())
                        .collect(Collectors.toSet());
                assertEquals(Set.of(Colors.of(scheme).primaryForeground()), fills, graphic.getParent()::toString);
            }
        });
    }

    @DisplayName("Color classes set the text fill and color")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testColorClassesSetTheTextFillAndColor(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Map<String, Color> classes = Map.of(Styles.PRIMARY, colors.primaryText(), Styles.MUTED,
                    colors.mutedForeground(), Styles.DESTRUCTIVE, colors.destructiveText());
            classes.forEach((styleClass, color) -> {
                // The graphic of a label has the text color of Modena for a label
                Region graphic = probe("-fx-text-background-color");
                Label label = styled(new Label("Label", graphic), styleClass);
                Text text = styled(new Text("Text"), styleClass);
                Region icon = styled(probe("-fx-color"), styleClass);
                render(scheme, new HBox(label, text, icon));

                assertEquals(color, label.getTextFill(), styleClass);
                assertEquals(color, fill(graphic), styleClass);
                assertEquals(color, text.getFill(), styleClass);
                assertEquals(color, fill(icon), styleClass);
            });
        });
    }

    /// In the dark scheme, as the card is the background in the light one.
    @DisplayName("Controls on a card keep the background")
    @Test
    void testControlsOnACardKeepTheBackground() {
        runOnFxThread(() -> {
            ListView<String> list = new ListView<>();
            TabPane tabs = new TabPane(new Tab("Tab"));
            TableView<String> table = table();
            ListView<String> titledList = new ListView<>();
            render(ColorScheme.DARK, styled(new VBox(list, tabs, table, new TitledPane("Title", titledList)),
                    Styles.CARD));

            assertEquals(Colors.DARK.background(), fills(list).getLast());
            assertEquals(Colors.DARK.background(), fills(titledList).getLast());
            assertEquals(Colors.DARK.background(), fills(region(tabs, ".tab-header-background")).getLast());
            assertEquals(Colors.DARK.background(), fills(region(table, ".column-header-background")).getLast());
            assertEquals(Colors.DARK.background(), fills(region(table, ".column-header")).getLast());
        });
    }

    /// The default button and the filled variants, so the neighbour does not cover their edge with its border.
    @DisplayName("A filled button of a group is on top of its neighbours, behind a focus ring")
    @ParameterizedTest
    @ValueSource(strings = { "default", Styles.PRIMARY, Styles.SECONDARY, Styles.DESTRUCTIVE })
    void testFilledButtonOfAGroupIsOnTop(String fill) {
        runOnFxThread(() -> {
            Button filled = new Button("Filled");
            if (fill.equals("default")) {
                filled.setDefaultButton(true);
            } else {
                filled.getStyleClass().add(fill);
            }
            Button outlined = new Button("Outlined");
            render(ColorScheme.LIGHT, new StackPane(styled(new HBox(filled, outlined), Styles.BUTTON_GROUP)));

            assertTrue(filled.getViewOrder() < outlined.getViewOrder());
            state(outlined, "focus-visible");
            assertTrue(outlined.getViewOrder() < filled.getViewOrder());
            clearState(outlined, "focus-visible");
            state(filled, "focus-visible");
            assertEquals(-1, filled.getViewOrder());
        });
    }

    @DisplayName("Font classes set the weight, style, underline and family")
    @Test
    void testFontClassesSetTheFont() {
        runOnFxThread(() -> {
            Label bold = styled(new Label("Bold"), Styles.BOLD);
            Label italic = styled(new Label("Italic"), Styles.ITALIC);
            Label underline = styled(new Label("Underline"), Styles.UNDERLINE);
            Label monospace = styled(new Label("Monospace"), Styles.MONOSPACE);
            render(ColorScheme.LIGHT, new VBox(bold, italic, underline, monospace));

            assertTrue(underline.isUnderline());
            assertEquals("Monospaced", monospace.getFont().getFamily());
            // The faces the system has, as JavaFX does not synthesize them
            Font font = underline.getFont();
            Font boldFont = Font.font(font.getFamily(), FontWeight.BOLD, font.getSize());
            Font italicFont = Font.font(font.getFamily(), FontPosture.ITALIC, font.getSize());
            assumeFalse(font.equals(boldFont) || font.equals(italicFont), "No bold or italic face");
            assertEquals(boldFont, bold.getFont());
            assertEquals(italicFont, italic.getFont());
        });
    }

    @DisplayName("Font size classes scale the font size")
    @ParameterizedTest
    @CsvSource({ "h1, 2.25", "h2, 1.875", "h3, 1.5", "h4, 1.25", "h5, 1.125", "h6, 1", "small, 0.875" })
    void testFontSizeClassesScaleTheFontSize(String styleClass, double scale) {
        runOnFxThread(() -> {
            Label reference = new Label("Reference");
            Label label = styled(new Label("Label"), styleClass);
            // Over a font set in code, so the class of scale 1 has something to reset
            label.setFont(Font.font(99));
            render(ColorScheme.LIGHT, new VBox(reference, label));

            assertEquals(reference.getFont().getSize() * scale, label.getFont().getSize(), 0.1);
            assertEquals(reference.getFont().getStyle(), label.getFont().getStyle());
        });
    }

    @DisplayName("A padding class overrides the card padding in every spacing preset")
    @ParameterizedTest
    @EnumSource(Spacing.class)
    void testPaddingClassOverridesTheCardPadding(Spacing spacing) {
        runOnFxThread(() -> {
            VBox padded = styled(new VBox(), Styles.P_0);
            VBox card = styled(new VBox(), Styles.CARD, Styles.P_0);
            render(ColorScheme.LIGHT, new StackPane(padded, card),
                    Theme.of(Palette.of()).withSpacing(spacing).stylesheets());

            assertEquals(padded.getPadding(), card.getPadding());
        });
    }

    /// Over the padding and gaps set in code, so the classes of step 0 have something to reset.
    @DisplayName("Spacing classes set the padding and the gaps, scaled by the spacing preset")
    @ParameterizedTest
    @CsvSource({ "COMPACT, 0.125", "DEFAULT, 0.25", "SPACIOUS, 0.375" })
    void testSpacingClassesSetThePaddingAndTheGaps(Spacing spacing, double unit) {
        runOnFxThread(() -> {
            for (int step = 0; step <= 8; step++) {
                Label reference = new Label("Reference");
                HBox box = styled(new HBox(), "p-" + step, "gap-" + step);
                box.setPadding(new Insets(99));
                box.setSpacing(99);
                GridPane grid = styled(new GridPane(), "gap-" + step);
                grid.setHgap(99);
                grid.setVgap(99);
                render(ColorScheme.LIGHT, new StackPane(reference, box, grid),
                        Theme.of(Palette.of()).withSpacing(spacing).stylesheets());

                double size = scaled(reference.getFont(), step * unit);
                Insets padding = box.getPadding();
                for (double space : List.of(padding.getTop(), padding.getRight(), padding.getBottom(),
                        padding.getLeft(), box.getSpacing(), grid.getHgap(), grid.getVgap())) {
                    assertEquals(size, space, EPS);
                }
            }
        });
    }

    @DisplayName("The style class constants are the classes the style class stylesheets add to the theme")
    @Test
    void testStyleClassConstantsAreTheStyleClasses() throws Exception {
        Set<String> constants = new TreeSet<>();
        for (Field field : Styles.class.getFields()) {
            constants.add((String) field.get(null));
        }
        Set<String> styleClasses = Css.styleClasses(Css.parse(Spacing.DEFAULT.css()));
        for (String stylesheet : List.of("styles/styles.css", "styles/rounded.css", "styles/effects.css")) {
            styleClasses.addAll(Css.styleClasses(Css.parse(Theme.class.getResource(stylesheet))));
        }
        styleClasses.removeAll(Css.styleClasses(Css.parse(Theme.class.getResource("theme.css"))));

        assertEquals(constants, styleClasses);
    }
}
