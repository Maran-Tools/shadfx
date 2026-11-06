package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static tools.maran.shadfx.Wcag.assertReadable;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the combo box, the choice box and the color picker.
///
/// @author Marius Hanl
class ComboBoxTest extends ThemedBaseTest {

    /// A color picker looks the same in each of its styles, its swatch is visible.
    @DisplayName("Combo box, choice box and color picker are outlined with a muted arrow")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testComboBoxChoiceBoxAndColorPickerAreOutlined(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
            ChoiceBox<String> choiceBox = new ChoiceBox<>(FXCollections.observableArrayList("Item"));
            ColorPicker colorPicker = new ColorPicker();
            ColorPicker button = styled(new ColorPicker(), ColorPicker.STYLE_CLASS_BUTTON);
            ColorPicker splitButton = styled(new ColorPicker(), ColorPicker.STYLE_CLASS_SPLIT_BUTTON);
            comboBox.getSelectionModel().select(0);
            render(scheme, new VBox(comboBox, choiceBox, colorPicker, button, splitButton));

            for (Region box : List.of(comboBox, choiceBox, colorPicker, button, splitButton)) {
                assertEquals(colors.outlineFill(), fill(box));
                assertEquals(colors.outline(), border(box));
                assertEquals(colors.mutedForeground(), fill(region(box, ".arrow")));
            }
            assertEquals(colors.foreground(), textFill(choiceBox, ".label"));
            for (ColorPicker picker : List.of(colorPicker, button, splitButton)) {
                assertEquals(colors.foreground(), textFill(picker, ".color-picker-label"));
                assertNull(region(picker, ".arrow-button").getBackground());
            }
            // WCAG 1.4.11: a swatch of the background color is visible by its border
            Shape swatch = (Shape) colorPicker.lookup(".picker-color-rect");
            assertEquals(colors.input(), swatch.getStroke());
            for (Region box : List.of(comboBox, choiceBox, colorPicker)) {
                state(box, "hover");
                assertEquals(colors.outlineHover(), fill(box));
                clearState(box, "hover");
                state(box, "showing");
                assertEquals(colors.outlineArmed(), fill(box));
                clearState(box, "showing");
            }
            for (Region box : List.of(comboBox, colorPicker)) {
                state(box, "armed");
                assertEquals(colors.outlineArmed(), fill(box));
            }
        });
    }

    /// The label applies the color and the arrow button opens the popup, so each has its own states.
    @DisplayName("The label and arrow button of a split color picker are divided and have their own states")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSplitColorPickerHalvesHaveTheirOwnStates(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ColorPicker picker = styled(new ColorPicker(), ColorPicker.STYLE_CLASS_SPLIT_BUTTON);
            render(scheme, new StackPane(picker));
            Region label = region(picker, ".color-picker-label");
            Region arrowButton = region(picker, ".arrow-button");

            assertEquals(colors.outline(), arrowButton.getBorder().getStrokes().getFirst().getLeftStroke());
            assertEquals(new Insets(0, 0, 0, 1), arrowButton.getBorder().getInsets());
            state(picker, "hover");
            state(arrowButton, "hover");
            assertEquals(colors.outlineFill(), fill(picker));
            assertEquals(colors.outlineHover(), fill(arrowButton));
            assertNull(label.getBackground());
            state(arrowButton, "pressed");
            assertEquals(colors.outlineArmed(), fill(arrowButton));
            clearState(arrowButton, "pressed");
            clearState(arrowButton, "hover");
            state(label, "hover");
            assertEquals(colors.outlineHover(), fill(label));
            state(label, "pressed");
            assertEquals(colors.outlineArmed(), fill(label));
            clearState(label, "pressed");
            clearState(label, "hover");
            state(picker, "showing");
            assertEquals(colors.outlineFill(), fill(picker));
            assertEquals(colors.outlineArmed(), fill(arrowButton));
        });
    }

    /// The selected item is shown in a list cell, which must not look like a selected cell of a list.
    @DisplayName("The button cell of a combo box is transparent, also in a bordered and striped cell")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testComboBoxButtonCellIsTransparent(ColorScheme scheme) {
        runOnFxThread(() -> {
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
            comboBox.getSelectionModel().select(0);
            ComboBox<String> inCell = new ComboBox<>();
            render(scheme, new VBox(comboBox, styled(new ListView<Control>(FXCollections.observableArrayList(inCell)),
                    Styles.BORDERED, Styles.STRIPED)));

            for (ComboBox<String> box : List.of(comboBox, inCell)) {
                assertEquals(List.of(Color.TRANSPARENT), fills(region(box, ".combo-box > .list-cell")));
            }
            assertReadable(textFill(comboBox, ".combo-box > .list-cell"), fill(comboBox));
        });
    }

    @DisplayName("An editable combo box has one border")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testEditableComboBoxHasOneBorder(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ComboBox<String> comboBox = editableComboBox();
            render(scheme, new StackPane(comboBox));

            assertEquals(colors.outline(), border(comboBox));
            assertEquals(new Insets(1), comboBox.getBorder().getInsets());
            assertEquals(Insets.EMPTY, comboBox.getEditor().getBorder().getInsets());

            assertEquals(colors.outlineFill(), fill(region(comboBox, ".arrow-button")));
            // Only the arrow button of a combo box that is not editable looks pressed with the popup
            state(comboBox, "showing");
            assertEquals(colors.outlineFill(), fill(region(comboBox, ".arrow-button")));
            Region arrowButton = region(comboBox, ".arrow-button");
            state(arrowButton, "hover");
            assertEquals(colors.outlineHover(), fill(arrowButton));
            state(arrowButton, "pressed");
            assertEquals(colors.outlineArmed(), fill(arrowButton));
        });
    }

    @DisplayName("The combo box popup is padded like a context menu, the selected cell is the primary")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testComboBoxPopupIsPaddedWithAPrimarySelection(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Selected", "Other"));
            comboBox.getSelectionModel().select(0);
            Parent popup = showPopup(scheme, comboBox);

            ListCell<?> selected = (ListCell<?>) popup.lookup(".list-cell:selected");
            assertEquals(quarterEm(selected.getFont()), region(popup, ".list-view").getPadding());
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(selected));
            assertEquals(colors.primaryForeground(), selected.getTextFill());
            Region other = region(popup, ".list-cell:odd");
            state(other, "hover");
            assertEquals(List.of(colors.mutedHover()), fills(other));
            // The scroll bar does not take the color of the combo box
            assertEquals(colors.background(), fill(region(popup, ".scroll-bar")));

            // The selected cell keeps the primary when hovered and when the window is not focused
            state(selected, "hover");
            clearState(region(popup, ".list-view"), "focused");
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(selected));
            assertEquals(colors.primaryForeground(), selected.getTextFill());
        });
    }

    @DisplayName("A focused item of the choice box popup is neutral, its check readable")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testChoiceBoxPopupFocusIsNeutral(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ChoiceBox<String> choiceBox = new ChoiceBox<>(FXCollections.observableArrayList("Selected", "Other"));
            choiceBox.getSelectionModel().select(0);
            Parent popup = showPopup(scheme, choiceBox);

            Region item = region(popup, ".menu-item");
            state(item, "focused");
            assertEquals(List.of(colors.mutedHover()), fills(item));
            assertEquals(colors.foreground(), textFill(item, ".label"));
            assertEquals(colors.foreground(), fill(region(item, ".radio")));
        });
    }

    @DisplayName("The squares of the color palette are framed, the empty custom ones are not filled")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testColorPaletteSquaresAreFramed(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ColorPicker picker = new ColorPicker();
            picker.getCustomColors().add(Color.CORAL);
            Parent popup = showPopup(scheme, picker);

            // WCAG 1.4.11: framed, so the white and the black square are visible on the popup
            for (Node rect : popup.lookupAll(".color-picker-grid > .color-square > .color-rect")) {
                assertEquals(colors.input(), ((Shape) rect).getStroke());
            }
            // The custom row is filled up with empty squares, which Modena fills white in code
            Shape empty = (Shape) popup.lookup(".color-square:disabled > .color-rect");
            assertNull(empty.getFill());
        });
    }

    @DisplayName("The placeholder of an empty combo box popup is readable")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testComboBoxPopupPlaceholderIsReadable(ColorScheme scheme) {
        runOnFxThread(() -> {
            ComboBox<String> comboBox = new ComboBox<>();
            comboBox.setPlaceholder(new Label("Empty"));
            Parent popup = showPopup(scheme, comboBox);

            Label placeholder = (Label) popup.lookup(".placeholder > .label");
            assertEquals(Colors.of(scheme).mutedForeground(), placeholder.getTextFill());
            assertReadable(placeholder.getTextFill(), fill(region(popup, ".list-view")));
        });
    }
}
