package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableView;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests of the cells of the list, table and tree table views, and the header of the latter two.
///
/// @author Marius Hanl
class VirtualizedTest extends ThemedBaseTest {

    @DisplayName("The cells of a list, table and tree table are padded in em")
    @Test
    void testCellsArePadded() {
        runOnFxThread(() -> {
            ListView<String> listView = new ListView<>(FXCollections.observableArrayList("Row"));
            TableView<String> tableView = table("Row");
            TreeTableView<String> treeTableView = treeTable("Row");
            render(ColorScheme.LIGHT, new VBox(listView, tableView, treeTableView));

            assertPadding(region(listView, ".list-cell"), 0.25, 0.5, 0.25, 0.5);
            assertPadding(region(tableView, ".table-cell"), 0.166667, 0.5, 0.166667, 0.5);
            assertPadding(region(treeTableView, ".tree-table-cell"), 0.166667, 0.5, 0.166667, 0.5);
        });
    }

    @DisplayName("A check box cell of a tree table is sized like the one of a table")
    @Test
    void testCheckBoxTreeTableCellHasTheTableRowHeight() {
        runOnFxThread(() -> {
            TableView<String> tableView = checkBoxTable(false, "Row");
            TreeTableView<String> treeTableView = checkBoxTreeTable(false, "Row");
            render(ColorScheme.LIGHT, new VBox(tableView, treeTableView));

            assertEquals(region(tableView, ".table-row-cell").getHeight(),
                    region(treeTableView, ".tree-table-row-cell").getHeight());
            // The text column of these tables sets the row height
            Labeled cell = (Labeled) treeTableView.lookup(".check-box-tree-table-cell");
            Labeled tableCell = (Labeled) tableView.lookup(".check-box-table-cell");
            assertEquals(tableCell.getAlignment(), cell.getAlignment());
            assertEquals(tableCell.getPadding(), cell.getPadding());
            assertEquals(((Region) tableCell.lookup(".check-box")).getPadding(),
                    ((Region) cell.lookup(".check-box")).getPadding());
            assertEquals(((Labeled) tableCell.lookup(".check-box")).getFont().getSize(),
                    ((Labeled) cell.lookup(".check-box")).getFont().getSize(), EPS);
        });
    }

    @DisplayName("The header of a table and a tree table is flat, with centered labels and a faint drag overlay")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTableHeaderIsFlat(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TableView<String> tableView = table("Row");
            TreeTableView<String> treeTableView = treeTable("Row");
            render(scheme, new VBox(tableView, treeTableView));

            for (Control view : List.of(tableView, treeTableView)) {
                assertEquals(colors.background(), fill(region(view, ".column-header-background")));
                assertEquals(colors.border(), fills(region(view, ".column-header")).getFirst());
                assertEquals(colors.background(), fills(region(view, ".column-header")).getLast());
                assertEquals(colors.primary(), fill(region(view, ".column-resize-line")));
                // Over the dragged column
                assertEquals(colors.foreground(), fill(region(view, ".column-overlay")));
                assertEquals(0.1, region(view, ".column-overlay").getOpacity(), EPS);
                assertEquals(TextAlignment.CENTER, ((Label) view.lookup(".column-header .label")).getTextAlignment());
            }
        });
    }

    /// The padding in em, as snapped by the layout.
    private static void assertPadding(Region region, double top, double right, double bottom, double left) {
        Insets padding = region.getPadding();
        double em = em();
        assertEquals(top * em, padding.getTop(), 0.1);
        assertEquals(right * em, padding.getRight(), 0.1);
        assertEquals(bottom * em, padding.getBottom(), 0.1);
        assertEquals(left * em, padding.getLeft(), 0.1);
    }
}
