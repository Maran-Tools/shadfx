package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TreeView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the scroll bar and scroll pane.
///
/// @author Marius Hanl
class ScrollTest extends ThemedBaseTest {

    @DisplayName("A scroll bar is 16 px wide, only its thumb is visible and it has no arrows")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testScrollBarIsAThumbWithoutArrows(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ScrollBar horizontal = new ScrollBar();
            ScrollBar vertical = new ScrollBar();
            vertical.setOrientation(Orientation.VERTICAL);
            render(scheme, new HBox(horizontal, vertical));

            for (ScrollBar scrollBar : List.of(horizontal, vertical)) {
                Region thumb = region(scrollBar, ".thumb");
                // Only the thumb, like shadcn/ui
                assertEquals(colors.background(), fill(scrollBar));
                assertEquals(colors.input(), fill(thumb));
                assertEquals(List.of(new Insets(3)), insets(thumb));
                state(thumb, "hover");
                assertEquals(colors.mutedForeground(), fill(thumb));
                state(thumb, "pressed");
                assertEquals(colors.foreground(), fill(thumb));
            }
            assertEquals(16, horizontal.prefHeight(-1));
            assertEquals(16, vertical.prefWidth(-1));
            for (String button : List.of(".increment-button", ".decrement-button")) {
                assertEquals(0, region(horizontal, button).prefWidth(-1));
                assertEquals(0, region(vertical, button).prefHeight(-1));
            }
        });
    }

    /// Modena moves them 1px over the frame, which makes them 15px.
    @DisplayName("The scroll bars of a list, tree or table are 16 px as well")
    @Test
    void testVirtualizedScrollBarsAre16px() {
        runOnFxThread(() -> {
            List<Region> views = List.of(new ListView<>(), new TreeView<>(), table(), treeTable("Root"));
            render(ColorScheme.LIGHT, new VBox(views.toArray(Node[]::new)));

            for (Region view : views) {
                List<Double> sizes = view.lookupAll(".virtual-flow > .scroll-bar").stream()
                        .map(ScrollBar.class::cast)
                        .map(bar -> bar.getOrientation() == Orientation.VERTICAL ? bar.prefWidth(-1)
                                : bar.prefHeight(-1))
                        .toList();
                assertEquals(List.of(16.0, 16.0), sizes, view::toString);
            }
        });
    }

    @DisplayName("A scroll pane has the background in its viewport and corner")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testScrollPaneHasTheBackground(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Label content = new Label("Content");
            content.setPrefSize(400, 400);
            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setPrefSize(100, 100);
            render(scheme, scrollPane);

            assertEquals(colors.background(), fill(region(scrollPane, ".viewport")));
            assertEquals(colors.background(), fill(region(scrollPane, ".corner")));
        });
    }
}
