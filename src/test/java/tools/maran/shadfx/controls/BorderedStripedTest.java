package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static tools.maran.shadfx.Wcag.assertReadable;

import java.util.List;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Control;
import javafx.scene.control.ListView;
import javafx.scene.control.PopupControl;
import javafx.scene.control.Skin;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests of the `bordered` and `striped` classes of the list, tree, table and tree table views.
///
/// @author Marius Hanl
class BorderedStripedTest extends ThemedBaseTest {

    @DisplayName("The column lines of a bordered table follow the ring of the focused row, not a selected one")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testBorderedColumnLinesFollowTheSelectedRow(ColorScheme scheme) {
        runOnFxThread(() -> {
            TableView<String> tableView = styled(table("Selected", "Other", "Focused"), Styles.BORDERED);
            TreeTableView<String> treeTableView = styled(treeTable("Selected", "Other", "Focused"), Styles.BORDERED);
            selectFirst(tableView).getFocusModel().focus(2);
            selectFirst(treeTableView).getFocusModel().focus(2);
            render(scheme, new VBox(tableView, treeTableView));

            assertBorderedRows(scheme, tableView, ".table-row-cell", ".table-cell");
            assertBorderedRows(scheme, treeTableView, ".tree-table-row-cell", ".tree-table-cell");
        });
    }

    @DisplayName("The lines of a bordered and striped view are drawn on the stripes")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testBorderedLinesAreDrawnOnTheStripes(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ListView<String> listView = styled(new ListView<>(FXCollections.observableArrayList("Even", "Odd")),
                    Styles.BORDERED, Styles.STRIPED);
            TableView<String> tableView = styled(table("Even", "Odd"), Styles.BORDERED, Styles.STRIPED);
            render(scheme, new VBox(listView, tableView));

            assertEquals(List.of(colors.border(), colors.stripe()), fills(region(listView, ".list-cell:filled:odd")));
            Region row = region(tableView, ".table-row-cell:filled:odd");
            assertEquals(colors.stripe(), fills(row).getLast());
            assertEquals(colors.border(), columnLine(region(row, ".table-cell")));
        });
    }

    @DisplayName("A bordered list and tree view have lines between the rows, a table between the columns")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testBorderedViewsHaveLinesBetweenRowsOrColumns(ColorScheme scheme) {
        runOnFxThread(() -> {
            ListView<String> listView = selectedList("Selected", "Other");
            TreeView<String> treeView = selectFirst(new TreeView<>(treeRoot("Selected", "Other")));
            TableView<String> tableView = cellSelectionTable();
            TreeTableView<String> treeTableView = cellSelectionTreeTable();
            TableView<String> plain = cellSelectionTable();
            List<Control> controls = List.of(listView, treeView, tableView, treeTableView);
            controls.forEach(control -> control.getStyleClass().add(Styles.BORDERED));
            render(scheme, new VBox(Stream.concat(controls.stream(), Stream.of(plain)).toArray(Node[]::new)));

            // The column line ends above the line of the row without making the row taller
            assertEquals(region(plain, ".table-row-cell").getHeight(),
                    region(tableView, ".table-row-cell").getHeight());
            assertEquals(new Insets(0, 0, 1, 0), lineInsets(region(tableView, ".table-cell")));

            assertRowLine(scheme, listView, ".list-cell");
            assertRowLine(scheme, treeView, ".tree-cell");
            assertColumnLines(scheme, tableView, ".table-cell");
            assertColumnLines(scheme, treeTableView, ".tree-table-cell");
        });
    }

    /// A popup takes its looked-up colors from its owner, as the filter popup of extended-table from its table.
    @DisplayName("A list in a popup owned by a striped view is not striped")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testListInAPopupOwnedByAStripedViewIsNotStriped(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ListView<String> listView = styled(new ListView<>(FXCollections.observableArrayList("Item")),
                    Styles.STRIPED);
            Stage stage = stage(scheme, listView);
            PopupControl popup = new PopupControl();
            ListView<String> popupList = new ListView<>(FXCollections.observableArrayList("Even", "Odd"));
            popup.setSkin(new Skin<>() {
                @Override
                public void dispose() {
                }

                @Override
                public Node getNode() {
                    return popupList;
                }

                @Override
                public PopupControl getSkinnable() {
                    return popup;
                }
            });
            popup.show(listView, 0, 0);
            applyCssAndLayout(popupRoot(stage));

            assertEquals(colors.background(), fills(region(popupList, ".list-cell:filled:odd")).getLast());
        });
    }

    /// Odd filled rows have the stripe, even and empty ones the base. A focused odd row has the ring on the
    /// stripe. Side by side, so each view shows all rows.
    @DisplayName("Every second filled row of a striped view has the stripe color, a selected one stays selected")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testStripedRowsHaveTheStripeColor(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            String[] items = { "Even", "Selected", "Even", "Odd" };
            ListView<String> listView = new ListView<>(FXCollections.observableArrayList(items));
            TreeView<String> treeView = new TreeView<>(treeRoot(items[0], "Selected", "Even", "Odd"));
            TableView<String> tableView = table(items);
            TreeTableView<String> treeTableView = treeTable(items[0], "Selected", "Even", "Odd");
            listView.getSelectionModel().select(1);
            treeView.getSelectionModel().select(1);
            tableView.getSelectionModel().select(1);
            treeTableView.getSelectionModel().select(1);
            List<Control> views = List.of(listView, treeView, tableView, treeTableView);
            List<String> selectors = List.of(".list-cell", ".tree-cell", ".table-row-cell", ".tree-table-row-cell");
            views.forEach(view -> styled(view, Styles.STRIPED));
            render(scheme, new HBox(views.toArray(Node[]::new)));

            for (int i = 0; i < views.size(); i++) {
                Control view = views.get(i);
                String selector = selectors.get(i);
                Region selected = region(view, selector + ":selected");
                for (Node node : view.lookupAll(selector + ":filled")) {
                    if (node != selected) {
                        boolean odd = node.getPseudoClassStates().contains(PseudoClass.getPseudoClass("odd"));
                        assertEquals(odd ? colors.stripe() : colors.background(), fills((Region) node).getLast(),
                                node::toString);
                    }
                }
                for (Node row : view.lookupAll(selector + ":empty")) {
                    assertEquals(colors.background(), fills((Region) row).getLast(), row::toString);
                }
                assertEquals(colors.mutedArmed(), fills(selected).getLast());
                assertReadable(labeled(selected).getTextFill(), colors.mutedArmed());

                state(view, "focused", "focus-visible");
                assertEquals(colors.primaryHover(), fills(selected).getLast());
                assertReadable(labeled(selected).getTextFill(), fills(selected).getLast());
                Region odd = (Region) view.lookupAll(selector + ":filled:odd").stream()
                        .filter(row -> row != selected)
                        .findFirst()
                        .orElseThrow();
                state(odd, "focused");
                assertEquals(colors.ring(), fills(odd).get(fills(odd).size() - 2));
                assertEquals(colors.stripe(), fills(odd).getLast());
            }
        });
    }

    /// Bordered with row selection, the column lines continue through the selected row and take the ring of the
    /// focused one, which keeps its height, the selection winning over the ring.
    private static void assertBorderedRows(ColorScheme scheme, Parent control, String row, String cell) {
        Colors colors = Colors.of(scheme);
        Region selectedRow = region(control, row + ":selected");
        Region focusedRow = region(control, row + ":focused");
        Region selected = region(selectedRow, cell);
        Region focused = region(focusedRow, cell);

        double height = focusedRow.prefHeight(-1);
        assertEquals(colors.border(), columnLine(selected));
        state(control, "focused", "focus-visible");
        assertEquals(colors.border(), columnLine(selected));
        assertEquals(colors.ring(), columnLine(focused));
        assertEquals(height, focusedRow.prefHeight(-1));

        state(selectedRow, "focused");
        assertEquals(colors.border(), columnLine(selected));
    }

    /// Bordered, the line between the columns follows the outline of a selected or focused cell.
    private static void assertColumnLines(ColorScheme scheme, Parent control, String selector) {
        Colors colors = Colors.of(scheme);
        Region selected = region(control, selector + ":selected");
        Region other = otherCell(control, selector, selected);

        assertEquals(colors.border(), columnLine(other));
        assertEquals(colors.mutedForeground(), columnLine(selected));
        state(control, "focused", "focus-visible");
        assertEquals(colors.primaryEdge(), columnLine(selected));
        state(other, "focused");
        assertEquals(colors.ring(), columnLine(other));
    }

    /// Bordered, a line below each row, which continues through the selected one.
    private static void assertRowLine(ColorScheme scheme, Parent control, String selector) {
        Colors colors = Colors.of(scheme);
        Region selected = region(control, selector + ":selected");
        Region other = otherCell(control, selector, selected);

        assertEquals(List.of(colors.border(), colors.background()), fills(other));
        assertEquals(new Insets(0, 0, 1, 0), insets(other).getLast());
        assertEquals(List.of(colors.border(), colors.mutedArmed()), fills(selected));
        state(control, "focused", "focus-visible");
        assertEquals(List.of(colors.border(), colors.primaryEdge(), colors.primaryHover()), fills(selected));
        assertEquals(List.of(Insets.EMPTY, new Insets(0, 0, 1, 0), new Insets(0, 0, 1, 3)), insets(selected));
        state(other, "focused");
        assertEquals(List.of(colors.border(), colors.ring(), colors.background()), fills(other));
        assertEquals(List.of(Insets.EMPTY, new Insets(0, 0, 1, 0), new Insets(2, 2, 3, 2)), insets(other));
    }

    private static Insets lineInsets(Region cell) {
        return cell.getBorder().getStrokes().getFirst().getInsets();
    }

}
