package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the tool bar.
///
/// @author Marius Hanl
class ToolBarTest extends ThemedBaseTest {

    @DisplayName("A tool bar has the background with a border toward the content")
    @ParameterizedTest
    @CsvSource({ "LIGHT, HORIZONTAL, , 0, 0, 1, 0", "DARK, HORIZONTAL, bottom, 1, 0, 0, 0",
            "LIGHT, VERTICAL, , 0, 1, 0, 0", "DARK, VERTICAL, right, 0, 0, 0, 1" })
    void testToolBarHasTheBackgroundWithABorderTowardTheContent(ColorScheme scheme, Orientation orientation,
                                                                 String position, double top, double right,
                                                                 double bottom, double left) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ToolBar toolBar = new ToolBar(new Button("Tool"));
            toolBar.setOrientation(orientation);
            if (position != null) {
                toolBar.getStyleClass().add(position);
            }
            render(scheme, new StackPane(toolBar));

            assertEquals(colors.background(), fill(toolBar));
            assertEquals(colors.border(), border(toolBar));
            assertEquals(new Insets(top, right, bottom, left), toolBar.getBorder().getInsets());
        });
    }

    /// In the dark scheme, as the muted hover is the border in the light one.
    @DisplayName("The tool bar overflow button has a muted arrow and a hover and pressed fill")
    @Test
    void testOverflowButtonHasAMutedArrowAndStateFills() {
        runOnFxThread(() -> {
            ToolBar toolBar = overflowToolBar();
            render(ColorScheme.DARK, new StackPane(toolBar));

            Region arrow = region(toolBar, ".tool-bar-overflow-button > .arrow");
            assertEquals(Colors.DARK.mutedForeground(), fill(arrow));
            // The button is padded around the arrow, so the focus ring surrounds it
            Region button = region(toolBar, ".tool-bar-overflow-button");
            assertEquals(new Insets(12), button.getPadding());
            assertNull(button.getBackground());
            state(button, "hover");
            assertEquals(Colors.DARK.mutedHover(), fill(button));
            assertEquals(Colors.DARK.mutedForeground(), fill(arrow));
            state(button, "pressed");
            assertEquals(Colors.DARK.mutedArmed(), fill(button));
        });
    }
}
