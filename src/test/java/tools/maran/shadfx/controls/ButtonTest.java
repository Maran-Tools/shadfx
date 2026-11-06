package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the buttons, menu buttons, toggle buttons and links, their variants and states.
///
/// @author Marius Hanl
class ButtonTest extends ThemedBaseTest {

    @DisplayName("A button is outlined, the default button primary")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testButtonIsOutlinedAndTheDefaultButtonPrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Button button = new Button("Button");
            Button defaultButton = defaultButton();
            // Without the style classes, the theme alone fills the default button
            render(scheme, new HBox(button, defaultButton),
                    Theme.of(Palette.of()).withUtilities(false).stylesheets());

            assertEquals(colors.outlineFill(), fill(button));
            assertEquals(colors.outline(), border(button));
            assertEquals(colors.foreground(), button.getTextFill());
            assertEquals(colors.primary(), fill(defaultButton));
            assertEquals(colors.primary(), border(defaultButton));
            assertEquals(colors.primaryForeground(), defaultButton.getTextFill());
        });
    }

    @DisplayName("Button variants have their fill and readable text")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testButtonVariantsHaveTheirFillAndText(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Button secondary = styled(new Button("secondary"), Styles.SECONDARY);
            Button outline = styled(new Button("outline"), Styles.OUTLINE);
            Button ghost = styled(new Button("ghost"), Styles.GHOST);
            // On a button, primary and destructive are variants, not the color classes
            Button primary = styled(new Button("primary"), Styles.PRIMARY);
            Button destructive = styled(new Button("destructive"), Styles.DESTRUCTIVE);
            // A variant wins against the default button, e.g. in a dialog
            List<Button> buttons = List.of(secondary, outline, ghost, primary, destructive);
            buttons.forEach(button -> button.setDefaultButton(true));
            render(scheme, new HBox(buttons.toArray(Node[]::new)));

            assertEquals(colors.primary(), fill(primary));
            assertEquals(colors.primaryForeground(), primary.getTextFill());
            assertEquals(colors.muted(), fill(secondary));
            assertEquals(colors.foreground(), secondary.getTextFill());
            assertEquals(colors.outlineFill(), fill(outline));
            assertEquals(colors.outline(), border(outline));
            assertEquals(colors.foreground(), outline.getTextFill());
            assertEquals(Color.TRANSPARENT, fill(ghost));
            assertEquals(Color.TRANSPARENT, border(ghost));
            assertEquals(colors.foreground(), ghost.getTextFill());
            assertEquals(colors.destructive(), fill(destructive));
            assertEquals(colors.destructiveForeground(), destructive.getTextFill());
        });
    }

    /// Also on the transparent ghost button.
    @DisplayName("A label or text as the graphic has the text color of its button")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testButtonGraphicHasTheTextColor(ColorScheme scheme) {
        runOnFxThread(() -> {
            ToggleButton selected = styled(new ToggleButton("selected ghost toggle"), Styles.GHOST);
            selected.setSelected(true);
            List<ButtonBase> buttons = Stream.<ButtonBase>concat(
                    Stream.of(Styles.PRIMARY, Styles.SECONDARY, Styles.OUTLINE, Styles.GHOST, Styles.DESTRUCTIVE)
                            .map(variant -> styled(new Button(variant), variant)),
                    Stream.of(styled(new ToggleButton("ghost toggle"), Styles.GHOST), selected)).toList();
            for (ButtonBase button : buttons) {
                button.setGraphic(new VBox(new Label("Label"), new Text("Text")));
            }
            render(scheme, new VBox(buttons.toArray(Node[]::new)));

            for (ButtonBase button : buttons) {
                VBox graphic = (VBox) button.getGraphic();
                assertEquals(button.getTextFill(), ((Label) graphic.getChildren().getFirst()).getTextFill(),
                        button::getText);
                assertEquals(button.getTextFill(), ((Text) graphic.getChildren().getLast()).getFill(),
                        button::getText);
            }
        });
    }

    @DisplayName("Button, menu button and split menu button variants have a hover, pressed and showing state")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testVariantsHaveHoverPressedAndShowingStates(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            // The ghost states follow the secondary button
            Map<String, List<Color>> states = Map.of(
                    Styles.PRIMARY, List.of(colors.primaryHover(), colors.primaryArmed()),
                    Styles.SECONDARY, List.of(colors.mutedHover(), colors.mutedArmed()),
                    Styles.OUTLINE, List.of(colors.outlineHover(), colors.outlineArmed()),
                    Styles.GHOST, List.of(colors.mutedHover(), colors.mutedArmed()),
                    Styles.DESTRUCTIVE, List.of(colors.destructiveHover(), colors.destructiveArmed()));

            states.forEach((variant, fills) -> assertStates(scheme, fills, variant));
            // Without a class, styled by the theme alone
            assertStates(scheme, states.get(Styles.OUTLINE));
            assertState(scheme, defaultButton(), "hover", colors.primaryHover());
            assertState(scheme, defaultButton(), "armed", colors.primaryArmed());
        });
    }

    @DisplayName("Menu and split menu button variants have their fill and readable text, the arrow in the text color")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testMenuButtonVariantsHaveTheirFillAndText(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Map<String, Color> fills = Map.of(Styles.PRIMARY, colors.primary(), Styles.SECONDARY, colors.muted(),
                    Styles.OUTLINE, colors.outlineFill(), Styles.GHOST, Color.TRANSPARENT,
                    Styles.DESTRUCTIVE, colors.destructive());

            fills.forEach((variant, fill) -> {
                MenuButton menuButton = styled(new MenuButton(variant), variant);
                SplitMenuButton splitMenuButton = styled(new SplitMenuButton(), variant);
                splitMenuButton.setText(variant);
                render(scheme, new HBox(menuButton, splitMenuButton));
                Region label = region(splitMenuButton, ".label");
                Region arrowButton = region(splitMenuButton, ".arrow-button");
                boolean outline = variant.equals(Styles.OUTLINE);

                assertEquals(fill, fill(menuButton), variant);
                assertEquals(fill, fill(label), variant);
                assertEquals(fill, fill(arrowButton), variant);
                assertEquals(outline ? colors.outline() : fill, border(menuButton), variant);
                assertEquals(outline ? colors.outline() : fill, border(label), variant);
                assertEquals(outline ? colors.outline() : Color.TRANSPARENT, border(arrowButton), variant);
                // The border of the label separates the arrow button of an outline, a gap the others
                assertEquals(List.of(outline ? Insets.EMPTY : new Insets(0, 0, 0, 1)), insets(arrowButton), variant);
                for (MenuButton button : List.of(menuButton, splitMenuButton)) {
                    Label text = (Label) button.lookup(".label");
                    assertReadable(text.getTextFill(), Color.TRANSPARENT.equals(fill) ? colors.background() : fill);
                    assertEquals(text.getTextFill(), fill(region(button, ".arrow")), variant);
                }
            });
        });
    }

    @DisplayName("A ghost toggle button is transparent until selected")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testGhostToggleButtonIsTransparentUntilSelected(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ToggleButton ghost = styled(new ToggleButton("Ghost"), Styles.GHOST);
            ToggleButton selected = styled(new ToggleButton("Selected"), Styles.GHOST);
            selected.setSelected(true);
            render(scheme, new HBox(ghost, selected));

            assertEquals(Color.TRANSPARENT, fill(ghost));
            assertEquals(Color.TRANSPARENT, border(ghost));
            assertEquals(colors.foreground(), ghost.getTextFill());
            assertEquals(colors.primary(), fill(selected));
            assertReadable(selected.getTextFill(), fill(selected));
            state(ghost, "hover");
            assertEquals(colors.mutedHover(), fill(ghost));
            state(ghost, "armed");
            assertEquals(colors.mutedArmed(), fill(ghost));
        });
    }

    /// Without a variant class, which [#testMenuButtonVariantsHaveTheirFillAndText] covers.
    @DisplayName("Menu button and split menu button are outlined by default")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testMenuButtonsAreOutlinedByDefault(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            MenuButton menuButton = new MenuButton("Menu");
            SplitMenuButton splitMenuButton = new SplitMenuButton();
            splitMenuButton.setText("Split");
            render(scheme, new VBox(menuButton, splitMenuButton));

            assertEquals(colors.outlineFill(), fill(menuButton));
            assertEquals(colors.outline(), border(menuButton));
            assertEquals(colors.foreground(), textFill(menuButton, ".label"));
            assertNull(splitMenuButton.getBackground());
            assertEquals(colors.outlineFill(), fill(region(splitMenuButton, ".label")));
            assertEquals(colors.outlineFill(), fill(region(splitMenuButton, ".arrow-button")));
            assertEquals(colors.foreground(), fill(region(splitMenuButton, ".arrow")));
            // The border of the label separates the arrow button, which is as high as the label
            Region arrowButton = region(splitMenuButton, ".arrow-button");
            assertEquals(colors.outline(), border(arrowButton));
            assertEquals(new Insets(1, 1, 1, 0), arrowButton.getBorder().getInsets());
            assertEquals(Insets.EMPTY, insets(arrowButton).getFirst());
        });
    }

    @DisplayName("A toggle button is outlined, filled with the primary when selected")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testToggleButtonIsOutlinedAndPrimaryWhenSelected(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ToggleButton unselected = new ToggleButton("Toggle");
            ToggleButton selected = new ToggleButton("Selected");
            selected.setSelected(true);
            // Without the style classes, which color the toggle button again
            render(scheme, new HBox(unselected, selected),
                    Theme.of(Palette.of()).withUtilities(false).stylesheets());

            assertEquals(colors.outlineFill(), fill(unselected));
            assertEquals(colors.outline(), border(unselected));
            assertEquals(colors.foreground(), unselected.getTextFill());
            assertEquals(colors.primary(), fill(selected));
            assertEquals(colors.primaryEdge(), border(selected));
            assertEquals(colors.primaryForeground(), selected.getTextFill());
            // WCAG 1.4.11: the selected state differs from the unselected one by more than its hue
            assertVisible(fill(selected), fill(unselected));
            state(unselected, "hover");
            assertEquals(colors.outlineHover(), fill(unselected));
            state(unselected, "armed");
            assertEquals(colors.outlineArmed(), fill(unselected));
            state(selected, "hover");
            assertEquals(colors.primaryHover(), fill(selected));
            state(selected, "armed");
            assertEquals(colors.primaryArmed(), fill(selected));
        });
    }

    /// Side by side, as in the custom color dialog, a pill after the first has no left border, like in Modena.
    @DisplayName("The pills of Modena share the border between them")
    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void testPillsShareTheBorderBetweenThem(boolean toggle) {
        runOnFxThread(() -> {
            List<ButtonBase> pills = Stream.of("left-pill", "center-pill", "right-pill")
                    .map(pill -> styled(toggle ? new ToggleButton(pill) : new Button(pill), pill))
                    .toList();
            render(ColorScheme.LIGHT, new HBox(pills.toArray(Node[]::new)));

            assertEquals(new BorderWidths(1), pills.getFirst().getBorder().getStrokes().getFirst().getWidths());
            for (ButtonBase pill : pills.subList(1, pills.size())) {
                assertEquals(new BorderWidths(1, 1, 1, 0), pill.getBorder().getStrokes().getFirst().getWidths(),
                        pill::getText);
            }
        });
    }

    /// Only `muted` on buttons, as `primary` and `destructive` are their variants.
    @DisplayName("The color classes do not color a control")
    @ParameterizedTest
    @ValueSource(strings = { Styles.PRIMARY, Styles.MUTED, Styles.DESTRUCTIVE })
    void testColorClassesDoNotColorAControl(String styleClass) {
        runOnFxThread(() -> {
            ToggleButton toggle = styled(new ToggleButton("Toggle"), styleClass);
            ToggleButton selected = styled(new ToggleButton("Selected"), styleClass);
            selected.setSelected(true);
            List<Region> controls = new ArrayList<>(List.of(toggle, styled(new TextField("Text"), styleClass),
                    styled(new ComboBox<>(), styleClass), styled(new ChoiceBox<>(), styleClass),
                    styled(new ColorPicker(), styleClass)));
            if (styleClass.equals(Styles.MUTED)) {
                controls.addAll(List.of(styled(new Button("Button"), styleClass),
                        styled(new MenuButton("Menu"), styleClass)));
            }
            HBox root = new HBox(selected);
            root.getChildren().addAll(controls);
            render(ColorScheme.DARK, root);

            for (Region control : controls) {
                assertEquals(Colors.DARK.outlineFill(), fill(control), control::toString);
                if (control instanceof ButtonBase || control instanceof TextField) {
                    assertEquals(Colors.DARK.foreground(), ((Text) control.lookup(".text")).getFill(),
                            control::toString);
                }
            }
            assertEquals(Colors.DARK.primary(), fill(selected));
            assertEquals(Colors.DARK.primaryForeground(), selected.getTextFill());
        });
    }

    @DisplayName("A link has no padding and the primary text color, its graphic as well")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testHyperlinkIsUnpaddedInThePrimaryText(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            // A graphic has one of the two text colors of Modena for a link
            List<Region> graphics = List.of(probe("-fx-accent"), probe("-fx-text-background-color"));
            Hyperlink hyperlink = new Hyperlink("Link", new HBox(graphics.getFirst(), graphics.getLast()));
            Hyperlink visited = new Hyperlink("Visited");
            visited.setVisited(true);
            render(scheme, new VBox(hyperlink, visited));

            assertEquals(colors.primaryText(), hyperlink.getTextFill());
            assertEquals(colors.primaryText(), visited.getTextFill());
            // Text in a line of text
            assertEquals(Insets.EMPTY, hyperlink.getPadding());
            List<Paint> linkColors = List.of(colors.primaryText(), colors.primaryText());
            assertEquals(linkColors, graphics.stream().map(ThemedBaseTest::fill).toList());
            assertLinkStates(colors, hyperlink);
            assertEquals(linkColors, graphics.stream().map(ThemedBaseTest::fill).toList());
        });
    }

    private static void assertState(ColorScheme scheme, ButtonBase button, String pseudoClass, Color fill) {
        render(scheme, new StackPane(button));
        state(button, pseudoClass);

        assertEquals(fill, fill(button), () -> button.getStyleClass() + ":" + pseudoClass);
        assertReadable(((Text) button.lookup(".text")).getFill(), fill);
    }

    private static void assertStates(ColorScheme scheme, List<Color> fills, String... variant) {
        assertState(scheme, styled(new Button("Button"), variant), "hover", fills.getFirst());
        assertState(scheme, styled(new Button("Button"), variant), "armed", fills.getLast());
        assertState(scheme, styled(new MenuButton("Menu"), variant), "hover", fills.getFirst());
        assertState(scheme, styled(new MenuButton("Menu"), variant), "armed", fills.getLast());
        assertState(scheme, styled(new MenuButton("Menu"), variant), "showing", fills.getLast());
        assertSplitMenuButtonStates(scheme, fills.getFirst(), fills.getLast(), variant);
    }

    /// The label and the arrow button are hovered and pressed on their own, the arrow button also while showing.
    private static void assertSplitMenuButtonStates(ColorScheme scheme, Color hover, Color armed, String... variant) {
        String name = String.join(" ", variant);
        SplitMenuButton hovered = splitMenuButton(scheme, variant);
        state(region(hovered, ".label"), "hover");
        state(region(hovered, ".arrow-button"), "hover");
        assertEquals(hover, fill(region(hovered, ".label")), name);
        assertEquals(hover, fill(region(hovered, ".arrow-button")), name);

        SplitMenuButton pressed = splitMenuButton(scheme, variant);
        state(region(pressed, ".label"), "hover");
        state(pressed, "armed");
        state(region(pressed, ".arrow-button"), "hover", "pressed");
        assertEquals(armed, fill(region(pressed, ".label")), name);
        assertEquals(armed, fill(region(pressed, ".arrow-button")), name);

        SplitMenuButton showing = splitMenuButton(scheme, variant);
        state(region(showing, ".arrow-button"), "hover");
        state(showing, "showing");
        assertEquals(armed, fill(region(showing, ".arrow-button")), name);
    }

    private static SplitMenuButton splitMenuButton(ColorScheme scheme, String... variant) {
        SplitMenuButton button = styled(new SplitMenuButton(), variant);
        render(scheme, new StackPane(button));
        return button;
    }
}
