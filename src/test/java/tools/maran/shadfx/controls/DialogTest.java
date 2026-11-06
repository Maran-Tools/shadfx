package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.maran.shadfx.Wcag.assertReadable;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Corners;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the dialogs: their buttons, header and details.
///
/// @author Marius Hanl
class DialogTest extends ThemedBaseTest {

    @DisplayName("Only the default button of the custom color dialog is primary")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testOnlyTheDefaultButtonOfTheCustomColorDialogIsPrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Parent dialog = customColorDialog(scheme, Theme.of(Palette.of()).stylesheets());

            List<Button> buttons = dialog.lookupAll(".button").stream().map(Button.class::cast).toList();
            assertEquals(3, buttons.size());
            for (Button button : buttons) {
                // The dialog opens under the pointer
                clearState(button, "hover");
                assertEquals(button.isDefaultButton() ? colors.primary() : colors.outlineFill(),
                        fill(button), button::getText);
                assertEquals(button.isDefaultButton() ? colors.primary() : colors.outline(),
                        border(button), button::getText);
                assertReadable(button.getTextFill(), fill(button));
            }
        });
    }

    @DisplayName("The colors of the custom color dialog are framed like the swatch of the color picker")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testCustomColorDialogFramesTheColors(ColorScheme scheme) {
        runOnFxThread(() -> {
            Parent dialog = customColorDialog(scheme, Theme.of(Palette.of()).stylesheets());

            for (String frame : List.of(".color-rect-border", ".color-bar", "#current-new-color-border")) {
                assertEquals(Colors.of(scheme).input(), border(region(dialog, frame)), frame);
            }
        });
    }

    /// The fill is inset 2px.
    @DisplayName("The frame of the controls in the custom color dialog follows the corners")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testCustomColorDialogControlsFollowTheCorners(Corners corners) {
        runOnFxThread(() -> {
            Parent dialog = customColorDialog(ColorScheme.LIGHT,
                    Theme.of(Palette.of()).withCorners(corners).stylesheets());
            double radius = corners == Corners.ROUNDED ? RADIUS : 0;

            assertEquals(List.of(new CornerRadii(corner(radius)), new CornerRadii(corner(Math.max(radius - 2, 0)))),
                    region(dialog, ".customcolor-controls-background").getBackground().getFills().stream()
                            .map(BackgroundFill::getRadii)
                            .toList());
        });
    }

    @DisplayName("The dialog header is flat")
    @Test
    void testDialogHeaderIsFlat() {
        runOnFxThread(() -> {
            DialogPane dialogPane = new DialogPane();
            dialogPane.setHeaderText("Header");
            render(ColorScheme.DARK, dialogPane);
            // Set by the Dialog that shows the pane
            state(dialogPane, "header");

            assertEquals(List.of(Colors.DARK.border(), Colors.DARK.background()),
                    fills(region(dialogPane, ".header-panel")));
        });
    }

    @DisplayName("The details button of a dialog is a link in the primary text color, reachable by keyboard")
    @Test
    void testDialogDetailsButtonIsALink() {
        runOnFxThread(() -> {
            DialogPane dialogPane = new DialogPane();
            dialogPane.setContentText("Content");
            dialogPane.setExpandableContent(new StackPane());
            render(ColorScheme.DARK, dialogPane);

            Hyperlink details = (Hyperlink) dialogPane.lookup(".details-button");
            assertLinkStates(Colors.DARK, details);
            // Modena takes it out of the focus traversal
            assertTrue(details.isFocusTraversable());
            state(details, "focused", "focus-visible");
            assertEquals(Colors.DARK.ring(), details.getBorder().getStrokes().getLast().getTopStroke());
        });
    }

    /// The frame and the ring are on its scroll pane, so the gap follows the font and the ring stays 3px outside.
    @DisplayName("A text area as the details of a dialog has a gap of 0.667em on its sides, with room for the focus ring")
    @ParameterizedTest
    @ValueSource(doubles = { 8, 20 })
    void testDialogDetailsTextAreaHasAGap(double fontSize) {
        runOnFxThread(() -> {
            TextArea details = new TextArea();
            DialogPane dialogPane = new DialogPane();
            dialogPane.setExpandableContent(details);
            render(ColorScheme.DARK, dialogPane, Theme.of(Palette.of()).withFontSize(fontSize).stylesheets());
            Region frame = region(details, ".scroll-pane");

            Insets padding = details.getPadding();
            assertEquals(0, padding.getTop() + padding.getBottom());
            // JavaFX rounds sizes to a tenth
            assertEquals(0.667 * fontSize, padding.getLeft(), 0.05);
            assertEquals(0.667 * fontSize, padding.getRight(), 0.05);
            assertNull(details.getBackground());
            assertNull(details.getBorder());
            assertEquals(List.of(Colors.DARK.outlineFill()), fills(frame));
            assertEquals(Colors.DARK.input(), border(frame));
            state(details, "focused");
            List<BorderStroke> strokes = frame.getBorder().getStrokes();
            assertEquals(List.of(Insets.EMPTY, new Insets(-3)), strokes.stream().map(BorderStroke::getInsets).toList());
            assertEquals(List.of(new BorderWidths(1), new BorderWidths(3)),
                    strokes.stream().map(BorderStroke::getWidths).toList());
            assertEquals(Colors.DARK.ring(), strokes.getLast().getTopStroke());
            assertNull(details.getBorder());
        });
    }

    /// Opens the custom color dialog of a color picker in a scene with the stylesheets and returns its root, in the
    /// color scheme, as the dialog is a stage of its own with the one of the OS.
    private static Parent customColorDialog(ColorScheme scheme, List<String> stylesheets) {
        Parent popup = showPopup(scheme, new ColorPicker(), stylesheets);
        ((Hyperlink) popup.lookup(".color-palette .hyperlink")).fire();
        Parent dialog = Window.getWindows().stream()
                .map(window -> window.getScene().getRoot())
                .filter(root -> root.getStyleClass().contains("custom-color-dialog"))
                .findFirst()
                .orElseThrow();
        dialog.getScene().getPreferences().setColorScheme(scheme);
        dialog.applyCss();
        return dialog;
    }
}
