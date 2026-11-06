package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckBoxTreeItem;
import javafx.scene.control.Control;
import javafx.scene.control.ListView;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.control.cell.CheckBoxTreeCell;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests of the selection and the focus of the list, tree, table and tree table views.
///
/// @author Marius Hanl
class SelectionTest extends ThemedBaseTest {

    /// The frame of a focused selected row.
    private static final Insets BAR = new Insets(0, 0, 0, 3);

    @DisplayName("A checked or indeterminate box stays visible on the primary of a focused selected cell")
    @ParameterizedTest
    @MethodSource("checkBoxCells")
    void testCheckedBoxIsVisibleInAFocusedSelectedCell(Supplier<Control> control, String selector,
                                                       ColorScheme scheme) {
        runOnFxThread(() -> {
            Control view = control.get();
            render(scheme, new StackPane(view));
            state(view, "focused");
            Region cell = region(view, selector + ":selected");
            CheckBox checkBox = (CheckBox) cell.lookup(".check-box");
            Region box = region(checkBox, ".box");

            assertVisible(border(box), fills(cell).getLast());
            checkBox.setSelected(false);
            checkBox.setIndeterminate(true);
            view.applyCss();
            assertVisible(border(box), fills(cell).getLast());
        });
    }

    @DisplayName("The disclosure arrow of a selected tree or tree table row stays visible, also when focused")
    @ParameterizedTest
    @MethodSource("trees")
    void testDisclosureArrowOfASelectedRowIsVisible(Supplier<Control> control, String selector, ColorScheme scheme) {
        runOnFxThread(() -> {
            Control view = control.get();
            render(scheme, view);

            assertDisclosureArrowIsVisible(view, selector);
            state(view, "focused");
            state(region(view, selector + ":selected"), "focused");
            assertDisclosureArrowIsVisible(view, selector);
        });
    }

    @DisplayName("A list and a tree view show the selection and the focus on their cells, without alternating rows")
    @ParameterizedTest
    @MethodSource("lists")
    void testListsShowTheSelectionAndTheFocus(Supplier<Control> control, String selector, ColorScheme scheme) {
        runOnFxThread(() -> {
            Control view = control.get();
            render(scheme, view);

            assertSelectedCell(view, selector, List.of(Colors.of(scheme).mutedArmed()));
            assertFocusedCell(scheme, view, selector, BAR, new Insets(2));
            assertEquals(Colors.of(scheme).background(), fills(region(view, selector + ":odd")).getLast());
        });
    }

    @DisplayName("Tables and tree tables show the selection and the focus on their rows or cells")
    @ParameterizedTest
    @MethodSource("tables")
    void testTablesShowTheSelectionAndTheFocus(Supplier<Control> rowSelection, Supplier<Control> cellSelection,
                                               String row, String cell, ColorScheme scheme) {
        runOnFxThread(() -> {
            Control rows = rowSelection.get();
            Control cells = cellSelection.get();
            render(scheme, new VBox(rows, cells));
            Colors colors = Colors.of(scheme);

            assertSelectedCell(rows, row, List.of(colors.border(), colors.mutedArmed()));
            assertEquals(new Insets(0, 0, 1, 0), frame(region(rows, row + ":selected")));
            assertSelectedCell(cells, cell, List.of(colors.mutedForeground(), colors.mutedArmed()));
            assertEquals(new Insets(1), frame(region(cells, cell + ":selected")));
            assertRowLines(scheme, cells, cell);
            assertFocusedCell(scheme, rows, row, BAR, new Insets(2));
            assertFocusedCell(scheme, cells, cell, new Insets(1), new Insets(2));
            assertRowWithoutRing(scheme, cells, row);
        });
    }

    /// WCAG 1.4.11 on the fill of the selected row.
    private static void assertDisclosureArrowIsVisible(Parent control, String selector) {
        Region row = region(control, selector + ":selected");
        assertVisible(fill(region(row, ".tree-disclosure-node > .arrow")), fills(row).getLast());
    }

    /// WCAG 2.4.13: the focused cell has a 2px ring inside the line of the row, also when focused by the mouse. The
    /// selected one has another fill, only for the keyboard focus.
    private static void assertFocusedCell(ColorScheme scheme, Parent control, String selector, Insets selectedFrame,
                                          Insets ringFrame) {
        Colors colors = Colors.of(scheme);
        state(control, "focused");
        clearState(control, "focus-visible");
        Region selected = region(control, selector + ":selected");
        List<Object> unfocused = background(selected);
        control.lookupAll(selector).forEach(cell -> state(cell, "focused"));
        assertEquals(unfocused, background(selected));
        assertRing(scheme, otherCell(control, selector, selected), ringFrame);
        state(control, "focus-visible");

        for (Node node : control.lookupAll(selector + ":filled")) {
            Region cell = (Region) node;
            if (cell.getPseudoClassStates().contains(PseudoClass.getPseudoClass("selected"))) {
                assertEquals(colors.primaryHover(), fills(cell).getLast());
                assertEquals(colors.primaryEdge(), outline(cell));
                assertEquals(selectedFrame, frame(cell));
                assertReadable(labeled(cell).getTextFill(), fills(cell).getLast());
            } else {
                assertRing(scheme, cell, ringFrame);
            }
        }
    }

    private static void assertRing(ColorScheme scheme, Region cell, Insets frame) {
        assertEquals(Colors.of(scheme).ring(), outline(cell));
        assertEquals(Colors.of(scheme).background(), fills(cell).getLast());
        assertEquals(frame, frame(cell));
    }

    /// Only the rows are separated, also by a selected or focused cell. Before the focus is asserted.
    private static void assertRowLines(ColorScheme scheme, Parent control, String selector) {
        Region selected = region(control, selector + ":selected");
        Region other = otherCell(control, selector, selected);

        assertEquals(Colors.of(scheme).border(), fills((Region) other.getParent()).getFirst());
        assertEquals(Color.TRANSPARENT, columnLine(other));
        assertEquals(Color.TRANSPARENT, columnLine(selected));
        state(control, "focused", "focus-visible");
        assertEquals(Color.TRANSPARENT, columnLine(selected));
        state(other, "focused");
        assertEquals(Color.TRANSPARENT, columnLine(other));
        clearState(other, "focused");
    }

    /// With cell selection, only the focused cell has the ring, not its row.
    private static void assertRowWithoutRing(ColorScheme scheme, Parent control, String selector) {
        Region row = (Region) List.copyOf(control.lookupAll(selector + ":filled")).getLast();
        state(control, "focused", "focus-visible");
        state(row, "focused");

        assertEquals(List.of(Colors.of(scheme).border(), Colors.of(scheme).background()), fills(row));
    }

    /// Without focus, a selected cell has the given fills and readable text.
    private static void assertSelectedCell(Parent control, String selector, List<Paint> fills) {
        Region cell = region(control, selector + ":selected");

        assertEquals(fills, fills(cell));
        assertReadable(labeled(cell).getTextFill(), fills(cell).getLast());
    }

    /// The fills of the cell and their insets, none for a cell without a background.
    private static List<Object> background(Region cell) {
        return cell.getBackground() == null ? List.of() : List.of(fills(cell), insets(cell));
    }

    private static Stream<Arguments> checkBoxCells() {
        return withSchemes(Stream.of(
                argumentSet("List cell", (Supplier<Control>) () -> {
                    ListView<String> listView = selectedList("Row");
                    listView.setCellFactory(CheckBoxListCell.forListView(_ -> new SimpleBooleanProperty(true)));
                    return listView;
                }, ".list-cell"),
                argumentSet("Tree cell", (Supplier<Control>) () -> {
                    CheckBoxTreeItem<String> root = new CheckBoxTreeItem<>("Row");
                    root.setSelected(true);
                    TreeView<String> treeView = new TreeView<>(root);
                    treeView.setCellFactory(CheckBoxTreeCell.forTreeView());
                    return selectFirst(treeView);
                }, ".tree-cell"),
                argumentSet("Table row", (Supplier<Control>) () -> checkBoxTable(false, "Row"), ".table-row-cell"),
                argumentSet("Table cell", (Supplier<Control>) () -> checkBoxTable(true, "Row"), ".table-cell"),
                argumentSet("Tree table row", (Supplier<Control>) () -> checkBoxTreeTable(false, "Row"),
                        ".tree-table-row-cell"),
                argumentSet("Tree table cell", (Supplier<Control>) () -> checkBoxTreeTable(true, "Row"),
                        ".tree-table-cell")));
    }

    /// The width of the fill below the last one per side.
    private static Insets frame(Region cell) {
        Insets outer = insets(cell).get(insets(cell).size() - 2);
        Insets inner = insets(cell).getLast();
        return new Insets(inner.getTop() - outer.getTop(), inner.getRight() - outer.getRight(),
                inner.getBottom() - outer.getBottom(), inner.getLeft() - outer.getLeft());
    }

    private static Stream<Arguments> lists() {
        return withSchemes(Stream.of(
                argumentSet("List view", (Supplier<Control>) () -> selectedList("Selected", "Other"), ".list-cell"),
                argumentSet("Tree view", (Supplier<Control>) SelectionTest::selectedTree, ".tree-cell")));
    }

    /// The fill below the last one, the first one of a row is its line.
    private static Paint outline(Region cell) {
        return fills(cell).get(fills(cell).size() - 2);
    }

    private static TreeView<String> selectedTree() {
        return selectFirst(new TreeView<>(treeRoot("Selected", "Other")));
    }

    private static Stream<Arguments> tables() {
        return withSchemes(Stream.of(
                argumentSet("Table view", (Supplier<Control>) () -> selectFirst(table("Selected", "Other")),
                        (Supplier<Control>) ThemedBaseTest::cellSelectionTable, ".table-row-cell", ".table-cell"),
                argumentSet("Tree table view",
                        (Supplier<Control>) () -> selectFirst(treeTable("Selected", "Other")),
                        (Supplier<Control>) ThemedBaseTest::cellSelectionTreeTable, ".tree-table-row-cell",
                        ".tree-table-cell")));
    }

    private static Stream<Arguments> trees() {
        return withSchemes(Stream.of(
                argumentSet("Tree view", (Supplier<Control>) SelectionTest::selectedTree, ".tree-cell"),
                argumentSet("Tree table view", (Supplier<Control>) () -> selectFirst(treeTable("Selected", "Other")),
                        ".tree-table-row-cell")));
    }
}
