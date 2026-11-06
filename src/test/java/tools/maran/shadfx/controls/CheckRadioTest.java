package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the checkbox and the radio button.
///
/// @author Marius Hanl
class CheckRadioTest extends ThemedBaseTest {

    @DisplayName("A check box is outlined, filled with the primary when checked")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testCheckBoxIsOutlinedAndPrimaryWhenChecked(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            CheckBox unchecked = new CheckBox("Unchecked");
            CheckBox checked = new CheckBox("Checked");
            checked.setSelected(true);
            CheckBox indeterminate = new CheckBox("Indeterminate");
            indeterminate.setIndeterminate(true);
            render(scheme, new VBox(unchecked, checked, indeterminate));

            assertEquals(colors.outlineFill(), fill(region(unchecked, ".box")));
            assertEquals(colors.input(), border(region(unchecked, ".box")));
            state(unchecked, "hover");
            assertEquals(colors.outlineHover(), fill(region(unchecked, ".box")));
            state(unchecked, "armed");
            assertEquals(colors.outlineArmed(), fill(region(unchecked, ".box")));
            for (CheckBox checkBox : List.of(checked, indeterminate)) {
                Region box = region(checkBox, ".box");
                assertEquals(colors.primary(), fill(box));
                assertEquals(colors.primaryEdge(), border(box));
                assertEquals(List.of(colors.primaryForeground()), fills(region(checkBox, ".mark")));
                assertVisible(fill(box), colors.background());
                assertEquals(List.of(new Insets(1)), insets(box));
                state(checkBox, "hover");
                assertEquals(colors.primaryHover(), fill(box));
                state(checkBox, "armed");
                assertEquals(colors.primaryArmed(), fill(box));
            }
        });
    }

    @DisplayName("A radio button is outlined, with a primary dot when selected, which keeps its fill")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testRadioButtonIsOutlinedWithAPrimaryDot(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            RadioButton radioButton = new RadioButton("Radio");
            radioButton.setSelected(true);
            render(scheme, radioButton);

            Region radio = region(radioButton, ".radio");
            assertEquals(colors.outlineFill(), fill(radio));
            assertEquals(colors.input(), border(radio));
            Region dot = region(radioButton, ".dot");
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(dot));
            assertEquals(List.of(Insets.EMPTY, new Insets(1)), insets(dot));
            assertEquals(colors.foreground(), radioButton.getTextFill());
            state(radioButton, "hover", "armed");
            assertEquals(colors.outlineFill(), fill(radio));
            radioButton.setSelected(false);
            clearState(radioButton, "armed");
            assertEquals(colors.outlineHover(), fill(radio));
            state(radioButton, "armed");
            assertEquals(colors.outlineArmed(), fill(radio));
        });
    }
}
