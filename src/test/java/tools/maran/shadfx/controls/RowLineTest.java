package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.scene.control.Control;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests of the pixels of the lines of rows, also after scrolling, which reorders the cells.
///
/// @author Marius Hanl
class RowLineTest extends ThemedBaseTest {

    /// The x of a pixel right of the arrow of a tree, left of the first column line. The rows have no text.
    private static final int X = 60;
    private static final Color LIGHT_PRIMARY = Color.web("#ffd700");

    @DisplayName("The column lines are not interrupted above a focused or selected row")
    @ParameterizedTest
    @MethodSource("borderedTables")
    void testColumnLinesAreNotInterrupted(Supplier<Control> views) {
        runOnFxThread(() -> {
            for (int row : new int[] { 3, 4 }) {
                Control view = views.get();
                selectionModel(view).clearAndSelect(row);
                render(ColorScheme.LIGHT, new StackPane(view), Theme.of(Palette.of(LIGHT_PRIMARY)).stylesheets());
                assertColumnLine(view);
                state(view, "focused", "focus-visible");
                assertColumnLine(view);

                selectionModel(view).clearSelection();
                applyCssAndLayout(view.getScene().getRoot());
                state(cell(view, row), "focused");
                assertColumnLine(view);
            }
        });
    }

    /// With a light primary, which has an edge.
    @DisplayName("The line between selected rows of a focused view is 1px, also after scrolling")
    @ParameterizedTest
    @MethodSource("views")
    void testLineBetweenFocusedSelectedRows(Supplier<Control> views) {
        runOnFxThread(() -> {
            Control view = views.get();
            render(ColorScheme.LIGHT, new StackPane(view), Theme.of(Palette.of(LIGHT_PRIMARY)).stylesheets());
            state(view, "focused");

            assertLines(view);
        });
    }

    @DisplayName("The line between rows that are not selected is 1px, a plain list and tree have none")
    @ParameterizedTest
    @MethodSource("views")
    void testLineBetweenRows(Supplier<Control> views) {
        runOnFxThread(() -> {
            Control view = views.get();
            selectionModel(view).clearSelection();
            render(ColorScheme.LIGHT, new StackPane(view));

            assertLinesOf1px(view);
        });
    }

    @DisplayName("The line between selected rows is 1px without focus, also after scrolling")
    @ParameterizedTest
    @MethodSource("views")
    void testLineBetweenSelectedRows(Supplier<Control> views) {
        runOnFxThread(() -> {
            Control view = views.get();
            render(ColorScheme.LIGHT, new StackPane(view));

            assertLines(view);
        });
    }

    /// No pixel of the background in the first rows.
    private static void assertColumnLine(Control view) {
        Region first = cell(view, 1);
        Region last = cell(view, 6);
        int x = (int) region(first, view instanceof TableView ? ".table-cell" : ".tree-table-cell").getWidth();
        int top = (int) first.localToScene(0, 0).getY() - (int) view.localToScene(0, 0).getY();
        int bottom = (int) last.localToScene(0, 0).getY() - (int) view.localToScene(0, 0).getY();
        List<String> line = column(view, x).subList(top, bottom);

        assertFalse(line.contains(Colors.of(ColorScheme.LIGHT).background().toString()), line::toString);
    }

    private static void assertLines(Control view) {
        assertLinesOf1px(view);
        for (int row : new int[] { 20, 23, 18, 40, 37, 5, 9 }) {
            scrollTo(view, row);
            applyCssAndLayout(view.getScene().getRoot());
        }
        assertLinesOf1px(view);
    }

    /// The lines of the rows, which a plain list and tree do not have.
    private static void assertLinesOf1px(Control view) {
        boolean plain = (view instanceof ListView || view instanceof TreeView)
                && !view.getStyleClass().contains(Styles.BORDERED);
        List<Integer> heights = lineHeights(view, Colors.of(ColorScheme.LIGHT).border());
        assertEquals(plain, heights.isEmpty(), heights::toString);
        assertTrue(plain || heights.size() > 5, heights::toString);
        assertTrue(heights.stream().allMatch(height -> height == 1), heights::toString);
    }

    private static Stream<Arguments> borderedTables() {
        return Stream.of(
                argumentSet("Table view", (Supplier<Control>) () -> styled(tableView(), Styles.BORDERED)),
                argumentSet("Tree table view", (Supplier<Control>) () -> styled(treeTableView(), Styles.BORDERED)));
    }

    private static Region cell(Control view, int index) {
        return view.lookupAll(".indexed-cell:filled").stream()
                .map(IndexedCell.class::cast)
                .filter(row -> !(row instanceof TableCell) && !(row instanceof TreeTableCell))
                .filter(row -> row.getIndex() == index)
                .findFirst()
                .orElseThrow();
    }

    /// The colors of the column of pixels at [#X].
    private static List<String> column(Control view) {
        return column(view, X);
    }

    private static List<String> column(Control view, int x) {
        PixelReader pixels = view.snapshot(null, null).getPixelReader();
        return IntStream.range(0, (int) view.getHeight()).mapToObj(y -> pixels.getColor(x, y).toString()).toList();
    }

    private static String[] items() {
        return Collections.nCopies(60, "").toArray(String[]::new);
    }

    /// The heights of the lines of the color, without the frame of the view.
    private static List<Integer> lineHeights(Control view, Paint line) {
        List<Integer> heights = new ArrayList<>();
        List<String> column = column(view);
        int height = 0;
        for (String color : column.subList(1, column.size() - 1)) {
            if (color.equals(line.toString())) {
                height++;
            } else if (height > 0) {
                heights.add(height);
                height = 0;
            }
        }
        return heights;
    }

    private static ListView<String> listView() {
        ListView<String> listView = new ListView<>(FXCollections.observableArrayList(items()));
        selectAll(listView.getSelectionModel());
        return listView;
    }

    private static void scrollTo(Control view, int row) {
        switch (view) {
            case ListView<?> list -> list.scrollTo(row);
            case TreeView<?> tree -> tree.scrollTo(row);
            case TableView<?> table -> table.scrollTo(row);
            case TreeTableView<?> treeTable -> treeTable.scrollTo(row);
            default -> throw new IllegalArgumentException(view.toString());
        }
    }

    private static void selectAll(MultipleSelectionModel<?> selectionModel) {
        selectionModel.setSelectionMode(SelectionMode.MULTIPLE);
        selectionModel.selectAll();
    }

    private static MultipleSelectionModel<?> selectionModel(Control view) {
        return switch (view) {
            case ListView<?> list -> list.getSelectionModel();
            case TreeView<?> tree -> tree.getSelectionModel();
            case TableView<?> table -> table.getSelectionModel();
            case TreeTableView<?> treeTable -> treeTable.getSelectionModel();
            default -> throw new IllegalArgumentException(view.toString());
        };
    }

    private static TableView<String> tableView() {
        TableView<String> table = table(items());
        selectAll(table.getSelectionModel());
        return table;
    }

    private static TreeTableView<String> treeTableView() {
        TreeTableView<String> treeTable = treeTable("", items());
        selectAll(treeTable.getSelectionModel());
        return treeTable;
    }

    private static TreeView<String> treeView() {
        TreeView<String> treeView = new TreeView<>(treeRoot("", items()));
        selectAll(treeView.getSelectionModel());
        return treeView;
    }

    private static Stream<Arguments> views() {
        return Stream.of(
                argumentSet("List view", (Supplier<Control>) RowLineTest::listView),
                argumentSet("Tree view", (Supplier<Control>) RowLineTest::treeView),
                argumentSet("Table view", (Supplier<Control>) RowLineTest::tableView),
                argumentSet("Tree table view", (Supplier<Control>) RowLineTest::treeTableView),
                argumentSet("Bordered list view", (Supplier<Control>) () -> styled(listView(), Styles.BORDERED)),
                argumentSet("Bordered tree view", (Supplier<Control>) () -> styled(treeView(), Styles.BORDERED)),
                argumentSet("Bordered table view", (Supplier<Control>) () -> styled(tableView(), Styles.BORDERED)),
                argumentSet("Bordered tree table view",
                        (Supplier<Control>) () -> styled(treeTableView(), Styles.BORDERED)));
    }
}
