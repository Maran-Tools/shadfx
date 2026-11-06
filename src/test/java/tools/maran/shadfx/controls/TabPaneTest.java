package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the tab pane, the plain one with the underlined tab and the floating one.
///
/// @author Marius Hanl
class TabPaneTest extends ThemedBaseTest {

    /// Modena removes it, as its tab content has a frame.
    @DisplayName("A table, tree or list in a tab keeps its frame")
    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void testControlInATabKeepsItsFrame(boolean floating) {
        runOnFxThread(() -> {
            List<Control> controls = List.of(new TableView<>(), new TreeTableView<>(), new ListView<>(),
                    new TreeView<>());
            VBox root = new VBox();
            for (Control control : controls) {
                TabPane tabPane = new TabPane(new Tab("Tab", control));
                if (floating) {
                    tabPane.getStyleClass().add(TabPane.STYLE_CLASS_FLOATING);
                }
                root.getChildren().add(tabPane);
            }
            render(ColorScheme.DARK, root);

            for (Control control : controls) {
                assertEquals(Colors.DARK.border(), fills(control).getFirst(), control::toString);
                assertEquals(List.of(Insets.EMPTY, new Insets(1)), insets(control), control::toString);
                assertEquals(new Insets(1), control.getPadding(), control::toString);
            }
        });
    }

    @DisplayName("A button and a combo box in a selected floating tab keep their own text color")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testControlsInSelectedFloatingTabKeepTheirTextColor(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TabPane tabPane = floatingTabPane();
            Button button = new Button("Button");
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
            comboBox.getSelectionModel().selectFirst();
            tabPane.getTabs().getFirst().setGraphic(new HBox(button, comboBox));
            render(scheme, new VBox(tabPane));

            assertEquals(colors.foreground(), button.getTextFill());
            assertEquals(colors.foreground(), textFill(comboBox, ".list-cell"));
        });
    }

    @DisplayName("A disabled tab shows no hover, a disabled selected tab keeps its look when hovered")
    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void testDisabledTabHasNoHover(boolean floating) {
        runOnFxThread(() -> {
            TabPane tabPane = overflowTabPane();
            if (floating) {
                tabPane.getStyleClass().add(TabPane.STYLE_CLASS_FLOATING);
            }
            render(ColorScheme.LIGHT, new VBox(tabPane));
            List<Node> tabs = List.copyOf(tabPane.lookupAll(".tab"));
            Region selected = (Region) tabs.getFirst();
            Region disabled = (Region) tabs.getLast();
            Background background = selected.getBackground();

            state(disabled, "hover");
            assertNull(disabled.getBackground());
            state(selected, "disabled", "hover");
            assertEquals(background, selected.getBackground());
        });
    }

    /// The skin puts the button at the bottom of the header, so it is moved up by the gap below the tabs.
    @DisplayName("The menu button of a floating tab pane is centered on the tabs like the one of a plain tab pane")
    @ParameterizedTest
    @ValueSource(doubles = { 8, 20 })
    void testFloatingMenuButtonIsCenteredAtAnyFontSize(double fontSize) {
        runOnFxThread(() -> {
            TabPane plain = overflowTabPane();
            TabPane floating = floatingTabPane();
            render(ColorScheme.LIGHT, new VBox(plain, floating),
                    Theme.of(Palette.of()).withFontSize(fontSize).stylesheets());

            assertEquals(menuButtonOffset(plain), menuButtonOffset(floating), 0.5);
        });
    }

    @DisplayName("A floating tab pane is a muted bar 0.667em above the unframed content")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testFloatingTabPaneIsAMutedBar(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TabPane tabPane = floatingTabPane();
            render(scheme, new VBox(tabPane));

            Region bar = region(tabPane, ".tab-header-area");
            assertEquals(List.of(colors.muted()), fills(bar));
            assertGap(insets(bar).getFirst());
            assertEquals(Insets.EMPTY, bar.getPadding());
            assertGap(region(tabPane, ".headers-region").getPadding());
            assertMenuButtonCentered(tabPane);
            Region content = region(tabPane, ".tab-content-area");
            assertNull(content.getBackground());
            assertEquals(Insets.EMPTY, content.getPadding());
        });
    }

    @DisplayName("The tooltip and context menu of a selected floating tab have the colors of a popup, not of the tab")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testPopupsOfSelectedFloatingTabAreReadable(ColorScheme scheme) {
        runOnFxThread(() -> {
            TabPane tabPane = floatingTabPane();
            Stage stage = stage(scheme, tabPane);
            Node tab = tabPane.lookup(".tab:selected");

            ContextMenu contextMenu = new ContextMenu(new MenuItem("Item"));
            contextMenu.show(tab, Side.BOTTOM, 0, 0);
            Parent popup = popupRoot(stage);
            assertReadable(textFill(popup, ".menu-item > .label"),
                    fill(region(popup, ".context-menu > .context-menu")));
            contextMenu.hide();

            Tooltip tooltip = new Tooltip("Tooltip");
            tooltip.show(tab, 0, 0);
            Label label = (Label) popupRoot(stage).lookupAll(".tooltip").stream()
                    .filter(Label.class::isInstance)
                    .findFirst()
                    .orElseThrow();
            assertReadable(label.getTextFill(), fill(label));
            tooltip.hide();
        });
    }

    @DisplayName("The selected tab of a floating tab pane is filled like a selected toggle button")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSelectedFloatingTabIsFilledWithThePrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TabPane tabPane = floatingTabPane();
            Label graphic = new Label("Graphic");
            tabPane.getTabs().getFirst().setGraphic(graphic);
            render(scheme, new VBox(tabPane));

            List<Node> tabs = List.copyOf(tabPane.lookupAll(".tab"));
            Region selected = (Region) tabs.getFirst();
            Region other = (Region) tabs.get(1);
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(selected));
            assertEquals(List.of(new Insets(3), new Insets(4)), insets(selected));
            assertEquals(new Insets(1), selected.getBorder().getStrokes().getFirst().getInsets());
            Paint text = textFill(selected, ".tab-label");
            assertEquals(colors.primaryForeground(), text);
            assertEquals(colors.primaryForeground(), graphic.getTextFill());
            Region close = region(selected, ".tab-close-button");
            // The text color of the selected tab, on which no other color is readable, so without a hover
            assertEquals(colors.primaryForeground(), fills(close).getLast());
            state(close, "hover");
            assertEquals(colors.primaryForeground(), fills(close).getLast());
            state(other, "hover");
            assertEquals(List.of(colors.mutedHover()), fills(other));
            assertEquals(List.of(new Insets(3)), insets(other));
            // WCAG 1.4.3 and 1.4.11: the text and the selected tab on the bar
            assertReadable(textFill(other, ".tab-label"), fill(other));
            assertVisible(fills(selected).getLast(), fill(region(tabPane, ".tab-header-area")));
        });
    }

    @DisplayName("The selected tab is underlined, a hovered one has a weaker line")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSelectedTabIsUnderlined(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TabPane tabPane = overflowTabPane();
            render(scheme, new VBox(tabPane));

            List<Node> tabs = List.copyOf(tabPane.lookupAll(".tab"));
            Region selected = (Region) tabs.getFirst();
            Region other = (Region) tabs.get(1);
            assertEquals(List.of(colors.primaryEdge(), colors.background()), fills(selected));
            assertEquals(new Insets(0, 0, 2, 0), insets(selected).getLast());
            assertEquals(colors.foreground(), textFill(selected, ".tab-label"));
            assertNull(other.getBackground());
            assertEquals(colors.foreground(), textFill(other, ".tab-label"));
            state(other, "hover");
            assertEquals(List.of(colors.input(), colors.background()), fills(other));
            assertEquals(List.of(Insets.EMPTY, new Insets(0, 0, 2, 0)), insets(other));
        });
    }

    @DisplayName("The close button of a tab is a muted cross, the foreground when hovered")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTabCloseButtonIsAMutedCross(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TabPane tabPane = new TabPane(new Tab("Tab"));
            render(scheme, tabPane);
            Region close = region(tabPane, ".tab-close-button");

            // The transparent background is the pointer target, without an effect, which costs a render pass
            assertEquals(List.of(Color.TRANSPARENT, colors.mutedForeground()), fills(close));
            assertNull(close.getEffect());
            state(close, "hover");
            assertEquals(List.of(Color.TRANSPARENT, colors.foreground()), fills(close));
        });
    }

    @DisplayName("The tab header has a line toward the content, the overflow button is flat and centered")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTabHeaderHasALineTowardTheContent(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TabPane tabPane = overflowTabPane();
            render(scheme, new VBox(tabPane));

            Region header = region(tabPane, ".tab-header-background");
            assertEquals(List.of(colors.border(), colors.background()), fills(header));
            assertEquals(List.of(Insets.EMPTY, new Insets(0, 0, 1, 0)), insets(header));
            Region downButton = region(tabPane, ".tab-down-button");
            assertEquals(List.of(Color.TRANSPARENT), fills(downButton));
            assertEquals(List.of(colors.mutedForeground()), fills(region(tabPane, ".tab-down-button > .arrow")));
            // Flat, without the bevel and shadow of Modena
            state(downButton, "hover");
            assertEquals(List.of(Color.TRANSPARENT, colors.mutedHover()), fills(downButton));
            assertEquals(List.of(new Insets(-4), Insets.EMPTY), insets(downButton));
            state(downButton, "pressed");
            assertEquals(List.of(Color.TRANSPARENT, colors.mutedArmed()), fills(downButton));
            assertMenuButtonCentered(tabPane);
        });
    }

    @DisplayName("On any side, the header line, the underline and the focus ring of the selected tab face the content")
    @ParameterizedTest
    @EnumSource(Side.class)
    void testTabsFaceTheContentOnAnySide(Side side) {
        runOnFxThread(() -> {
            TabPane tabPane = new TabPane(new Tab("Tab", new Label("Content")));
            tabPane.setSide(side);
            render(ColorScheme.DARK, new VBox(tabPane));
            state(tabPane, "focused", "focus-visible");
            Region tab = region(tabPane, ".tab:selected");
            BorderStroke ring = tab.getBorder().getStrokes().getFirst();

            assertEquals(List.of(Colors.DARK.primaryEdge(), Colors.DARK.background()), fills(tab));
            assertLineFacesTheContent(tabPane, region(tabPane, ".tab-header-background"));
            assertLineFacesTheContent(tabPane, tab);
            // The ring ends at the underline
            assertEquals(insets(tab).getLast(), ring.getInsets());
        });
    }

    /// The gap of 0.667em toward the content, which JavaFX rounds to a tenth.
    private static void assertGap(Insets insets) {
        assertEquals(0, insets.getTop() + insets.getRight() + insets.getLeft());
        assertEquals(0.667 * em(), insets.getBottom(), 0.05);
    }

    /// The edge with the line, which the last fill leaves uncovered, is closer to the content than the opposite edge.
    private static void assertLineFacesTheContent(TabPane tabPane, Region region) {
        Insets line = insets(region).getLast();
        Bounds bounds = region.getLayoutBounds();
        double x = line.getLeft() > 0 ? bounds.getMinX() : line.getRight() > 0 ? bounds.getMaxX() : bounds.getCenterX();
        double y = line.getTop() > 0 ? bounds.getMinY() : line.getBottom() > 0 ? bounds.getMaxY() : bounds.getCenterY();
        Node content = tabPane.lookup(".tab-content-area");
        Bounds contentBounds = content.localToScene(content.getLayoutBounds());
        Point2D center = new Point2D(contentBounds.getCenterX(), contentBounds.getCenterY());

        assertTrue(region.localToScene(x, y).distance(center)
                < region.localToScene(2 * bounds.getCenterX() - x, 2 * bounds.getCenterY() - y).distance(center),
                () -> region + " " + line);
    }

    /// The menu button of the tabs that do not fit is centered on the tabs, not at the bottom of the header.
    private static void assertMenuButtonCentered(TabPane tabPane) {
        assertEquals(0, menuButtonOffset(tabPane), 1);
    }

    /// The vertical offset of the arrow of the menu button from the center of the tab labels.
    private static double menuButtonOffset(TabPane tabPane) {
        Node arrow = tabPane.lookup(".tab-down-button > .arrow");
        Node label = tabPane.lookup(".tab-label");
        return arrow.localToScene(arrow.getLayoutBounds()).getCenterY()
                - label.localToScene(label.getLayoutBounds()).getCenterY();
    }
}
