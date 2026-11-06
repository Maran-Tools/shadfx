package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.css.CssMetaData;
import javafx.geometry.Insets;
import javafx.scene.control.Control;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the text field, password field, text area and spinner.
///
/// @author Marius Hanl
class TextInputTest extends ThemedBaseTest {

    @DisplayName("A text area is outlined like a text field, its text starts at the same place")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTextAreaIsOutlinedLikeATextField(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TextArea textArea = new TextArea("A long line of text ".repeat(50) + "\nText".repeat(50));
            TextField textField = new TextField();
            render(scheme, new VBox(textArea, textField));

            assertEquals(colors.input(), border(textArea));
            assertEquals(colors.outlineFill(), fill(textArea));
            // Opaque for LCD text in the cached viewport
            assertEquals(colors.outlineFill(), fill(region(textArea, ".viewport")));
            // Filled parts would cover the rounded corners
            assertNull(region(textArea, ".content").getBackground());
            for (String part : List.of(".scroll-bar", ".corner")) {
                assertEquals(Color.TRANSPARENT, fill(region(textArea, part)));
            }
            // Away from the rounded border
            assertEquals(new Insets(5, 5, 5, 0), region(textArea, ".scroll-bar:vertical").getPadding());
            assertEquals(new Insets(0, 5, 5, 5), region(textArea, ".scroll-bar:horizontal").getPadding());
            // The text starts where the one of a text field does
            assertEquals(Insets.EMPTY, region(textArea, ".scroll-pane").getPadding());
            assertEquals(textField.getPadding(), region(textArea, ".content").getPadding());
        });
    }

    @DisplayName("Like a list, a text area has no frame of its own and square corners in a split or titled pane")
    @Test
    void testTextAreaInASplitOrTitledPaneIsFrameless() {
        runOnFxThread(() -> {
            TextArea inSplitPane = new TextArea();
            TextArea inTitledPane = new TextArea();
            render(ColorScheme.LIGHT, new VBox(new SplitPane(inSplitPane), new TitledPane("Title", inTitledPane)));

            for (TextArea textArea : List.of(inSplitPane, inTitledPane)) {
                assertEquals(Color.TRANSPARENT, border(textArea));
                assertEquals(CornerRadii.EMPTY, backgroundRadii(textArea));
                assertEquals(CornerRadii.EMPTY, borderRadii(textArea));
                assertEquals(CornerRadii.EMPTY, backgroundRadii(region(textArea, ".viewport")));
            }
        });
    }

    @DisplayName("Text and password fields are outlined, the selection is muted, the primary when focused")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTextFieldsAreOutlinedWithAMutedSelection(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TextField textField = new TextField();
            PasswordField passwordField = new PasswordField();
            render(scheme, new VBox(textField, passwordField));

            for (Region field : List.of(textField, passwordField)) {
                assertEquals(colors.outlineFill(), fill(field));
                assertEquals(colors.input(), border(field));
            }

            assertEquals(colors.foreground(), skinPaint(textField, "-fx-text-fill"));
            assertEquals(colors.mutedForeground(), skinPaint(textField, "-fx-prompt-text-fill"));
            // Unfocused like a selected cell
            assertEquals(colors.muted(), skinPaint(textField, "-fx-highlight-fill"));
            assertEquals(colors.foreground(), skinPaint(textField, "-fx-highlight-text-fill"));
            state(textField, "focused");
            assertEquals(colors.primary(), skinPaint(textField, "-fx-highlight-fill"));
            assertEquals(colors.primaryForeground(), skinPaint(textField, "-fx-highlight-text-fill"));
        });
    }

    @DisplayName("A spinner is outlined with one border and muted arrows")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSpinnerIsOutlinedWithOneBorder(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Spinner<Integer> spinner = new Spinner<>(0, 10, 5);
            render(scheme, spinner);

            assertEquals(colors.outlineFill(), fill(spinner));
            assertEquals(colors.outline(), border(spinner));
            assertEquals(colors.mutedForeground(), fill(region(spinner, ".increment-arrow")));
            assertEquals(colors.mutedForeground(), fill(region(spinner, ".decrement-arrow")));
            assertEquals(Insets.EMPTY, spinner.getPadding());
            assertEquals(Insets.EMPTY, spinner.getEditor().getBorder().getInsets());
            for (String selector : List.of(".increment-arrow-button", ".decrement-arrow-button")) {
                Region button = region(spinner, selector);
                assertEquals(List.of(colors.outlineFill()), fills(button));
                state(button, "hover");
                assertEquals(colors.outlineHover(), fill(button));
                state(button, "pressed");
                assertEquals(colors.outlineArmed(), fill(button));
            }
        });
    }

    /// Returns a paint the skin of the control styles, e.g. `-fx-highlight-fill` of a text input.
    @SuppressWarnings("unchecked")
    private static Paint skinPaint(Control control, String property) {
        CssMetaData<Control, Paint> metaData = (CssMetaData<Control, Paint>) control.getCssMetaData().stream()
                .filter(data -> data.getProperty().equals(property))
                .findFirst()
                .orElseThrow();
        return metaData.getStyleableProperty(control).getValue();
    }
}
