package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the split pane divider.
///
/// @author Marius Hanl
class SplitPaneTest extends ThemedBaseTest {

    @DisplayName("The divider of a split pane is a muted bar between two lines, with a wider pointer target")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSplitPaneDividerIsABarWithAWiderTarget(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            SplitPane horizontal = new SplitPane(new StackPane(), new StackPane());
            SplitPane vertical = new SplitPane(new StackPane(), new StackPane());
            vertical.setOrientation(Orientation.VERTICAL);
            render(scheme, new VBox(horizontal, vertical));

            for (SplitPane splitPane : List.of(horizontal, vertical)) {
                assertEquals(colors.border(), fill(splitPane));
                assertEquals(List.of(Color.TRANSPARENT, colors.border(), colors.muted()),
                        fills(region(splitPane, ".split-pane-divider")));
            }
            // The transparent fill is the pointer target, wider than the divider
            assertEquals(List.of(new Insets(0, -9, 0, -9), Insets.EMPTY, new Insets(0, 1, 0, 1)),
                    insets(region(horizontal, ".split-pane-divider")));
            assertEquals(List.of(new Insets(-9, 0, -9, 0), Insets.EMPTY, new Insets(1, 0, 1, 0)),
                    insets(region(vertical, ".split-pane-divider")));
        });
    }
}
