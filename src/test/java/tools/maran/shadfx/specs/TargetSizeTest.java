package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Pagination;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TreeTableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Tests WCAG 2.5.8 Target Size (Minimum): the pointer targets are at least 24 x 24 px.
///
/// @author Marius Hanl
class TargetSizeTest extends ThemedBaseTest {

    /// The targets of the controls. Left out:
    /// - list and tree cells, which have no minimum height
    /// - stacked spinner arrows, color palette squares and the table menu button, whose size JavaFX fixes
    /// - tree arrows, as a double click on the row expands it too
    /// - check boxes, radio buttons and links, which meet it with 4 px between them
    private static final List<String> TARGETS = List.of(".button", ".toggle-button", ".menu-button",
            ".split-menu-button > .label", ".split-menu-button > .arrow-button", ".choice-box", ".combo-box",
            ".combo-box:editable > .arrow-button", ".date-picker > .arrow-button", ".color-picker", ".text-field",
            ".slider > .thumb", ".tab", ".tab-close-button", ".tab-down-button", ".titled-pane > .title",
            ".table-row-cell", ".table-cell", ".tree-table-row-cell", ".tree-table-cell", ".column-header",
            ".number-button", ".bullet-button", ".left-arrow-button", ".right-arrow-button",
            ".menu-bar > .container > .menu-button", ".tool-bar-overflow-button", ".split-pane-divider",
            ".details-button", ".spinner > .increment-arrow-button", ".spinner > .decrement-arrow-button");

    private static final List<String> POPUP_TARGETS = List.of(".menu-item", ".day-cell",
            ".date-picker-popup > .month-year-pane > .spinner > .button");

    /// The targets sized in px, which keep their size with a small font.
    private static final List<String> PX_TARGETS = List.of(".slider > .thumb", ".tab-close-button",
            ".tab-down-button", ".number-button", ".bullet-button", ".left-arrow-button", ".right-arrow-button",
            ".tool-bar-overflow-button");

    private static final List<String> PX_POPUP_TARGETS =
            List.of(".date-picker-popup > .month-year-pane > .spinner > .button");

    private final List<Runnable> popupOwners = new ArrayList<>();

    @DisplayName("The pointer targets are at least 24 x 24 px (WCAG 2.5.8), the scroll bar 16 px")
    @Test
    void testPointerTargetsAreAtLeast24px() {
        runOnFxThread(() -> {
            List<String> small = new ArrayList<>();
            Stage stage = stage(ColorScheme.LIGHT, Theme.of(Palette.of()).withFontSize(12).stylesheets(),
                    new FlowPane(controls()));
            Parent root = stage.getScene().getRoot();
            measure(List.of(root), TARGETS, 24, small);
            measure(List.of(root), List.of(".scroll-bar > .thumb"), 16, small);
            measure(showPopups(stage), POPUP_TARGETS, 24, small);

            assertEquals(List.of(), small);
        });
    }

    @DisplayName("The targets sized in px are at least 24 x 24 px with a small font")
    @Test
    void testPxTargetsAreAtLeast24pxWithASmallFont() {
        runOnFxThread(() -> {
            List<String> small = new ArrayList<>();
            Stage stage = stage(ColorScheme.LIGHT, Theme.of(Palette.of()).withFontSize(8).stylesheets(),
                    new FlowPane(controls()));
            measure(List.of(stage.getScene().getRoot()), PX_TARGETS, 24, small);
            measure(showPopups(stage), PX_POPUP_TARGETS, 24, small);

            assertEquals(List.of(), small);
        });
    }

    /// Shows the popups of the controls and a context menu and returns their roots.
    private List<Parent> showPopups(Stage stage) {
        popupOwners.forEach(Runnable::run);
        new ContextMenu(new MenuItem("Item"), new Menu("Menu")).show(stage);
        List<Parent> popups = Window.getWindows().stream()
                .filter(window -> window != stage)
                .map(window -> window.getScene().getRoot())
                .toList();
        popups.forEach(ThemedBaseTest::applyCssAndLayout);
        return popups;
    }

    /// Adds every shown target smaller than the minimum or not picked within its bounds, and every selector without a
    /// shown target.
    private static void measure(List<Parent> roots, List<String> selectors, double min, List<String> small) {
        for (String selector : selectors) {
            List<Node> nodes = roots.stream().flatMap(root -> root.lookupAll(selector).stream()).toList();
            if (nodes.stream().noneMatch(TargetSizeTest::shown)) {
                small.add(selector + " not shown");
            }
            for (Node node : nodes) {
                // Picked within its local bounds, which include a target larger than the layout
                Bounds bounds = node.getBoundsInLocal();
                if (shown(node) && bounds.getWidth() > 0 && (bounds.getWidth() < min - 0.01
                        || bounds.getHeight() < min - 0.01
                        || !node.contains(bounds.getMinX() + 0.5, bounds.getMinY() + 0.5)
                        || !node.contains(bounds.getMaxX() - 0.5, bounds.getMaxY() - 0.5))) {
                    small.add("%s in %s: %.1f x %.1f".formatted(selector, node.getParent().getStyleClass(),
                            bounds.getWidth(), bounds.getHeight()));
                }
            }
        }
    }

    private static boolean shown(Node node) {
        for (Node parent = node; parent != null; parent = parent.getParent()) {
            if (!parent.isVisible()) {
                return false;
            }
        }
        return true;
    }

    private Node[] controls() {
        TableView<String> table = table("Row");
        table.setPrefSize(200, 100);
        TreeTableView<String> treeTable = treeTable("Root", "Child");
        treeTable.setPrefSize(200, 100);

        Node[] spinners = Stream.of(Spinner.STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL,
                        Spinner.STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL, Spinner.STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL)
                .map(styleClass -> styled(new Spinner<Integer>(0, 10, 5), styleClass))
                .toArray(Node[]::new);

        Pagination bullets = styled(new Pagination(5), Pagination.STYLE_CLASS_BULLET);

        ScrollBar vertical = new ScrollBar();
        vertical.setOrientation(Orientation.VERTICAL);

        SplitMenuButton splitMenuButton = new SplitMenuButton(new MenuItem("Item"));
        splitMenuButton.setText("Split");

        DialogPane dialogPane = new DialogPane();
        dialogPane.setContentText("Content");
        dialogPane.setExpandableContent(new StackPane());

        DatePicker datePicker = new DatePicker(DATE);
        MenuButton menuButton = new MenuButton("Menu", null, new MenuItem("Item"));
        ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
        ChoiceBox<String> choiceBox = new ChoiceBox<>(FXCollections.observableArrayList("Item"));
        popupOwners.addAll(List.of(datePicker::show, menuButton::show, choiceBox::show));

        return new Node[] { new Button("Button"), new ToggleButton("Toggle"), menuButton, splitMenuButton,
                choiceBox, comboBox, editableComboBox(), datePicker, new ColorPicker(), new TextField(),
                new HBox(spinners), new Slider(), new ScrollBar(), vertical, overflowTabPane(),
                new TitledPane("Title", new StackPane()),
                new Accordion(new TitledPane("First", new StackPane()), new TitledPane("Second", new StackPane())),
                table, treeTable, new Pagination(5), bullets,
                new MenuBar(new Menu("File"), new Menu("Edit")), overflowToolBar(),
                new SplitPane(new StackPane(), new StackPane()), dialogPane };
    }
}
