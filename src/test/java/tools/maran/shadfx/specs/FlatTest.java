package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Pagination;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests that the parts are flat, without the bevel and shadow of Modena.
///
/// @author Marius Hanl
class FlatTest extends ThemedBaseTest {

    @DisplayName("Flat parts have no background insets, which are the bevel and shadow in Modena")
    @ParameterizedTest
    @MethodSource("flatParts")
    void testPartIsFlat(Supplier<Region> control, List<String> selectors) {
        runOnFxThread(() -> {
            Region region = control.get();
            render(ColorScheme.LIGHT, new StackPane(region));

            for (String selector : selectors) {
                assertEquals(Set.of(Insets.EMPTY), Set.copyOf(insets(region(region, selector))), selector);
            }
        });
    }

    private static Arguments flat(String name, Supplier<Region> control, String... selectors) {
        return argumentSet(name, control, List.of(selectors));
    }

    private static Stream<Arguments> flatParts() {
        return Stream.of(
                flat("Button", () -> new Button("Button"), ".button"),
                flat("Toggle button", () -> new ToggleButton("Toggle"), ".toggle-button"),
                flat("Text field", TextField::new, ".text-field"),
                flat("Password field", PasswordField::new, ".password-field"),
                flat("Text area", TextArea::new, ".text-area"),
                flat("Check box", () -> new CheckBox("Check"), ".box"),
                flat("Selected check box", () -> {
                    CheckBox checkBox = new CheckBox("Check");
                    checkBox.setSelected(true);
                    return checkBox;
                }, ".mark"),
                flat("Indeterminate check box", () -> {
                    CheckBox checkBox = new CheckBox("Check");
                    checkBox.setIndeterminate(true);
                    return checkBox;
                }, ".mark"),
                flat("Menu button", () -> new MenuButton("Menu"), ".arrow"),
                flat("Split menu button", SplitMenuButton::new, ".arrow"),
                flat("Titled pane", () -> new TitledPane("Title", new Label("Content")), ".arrow"),
                flat("Combo box", ComboBox<String>::new, ".combo-box", ".arrow"),
                flat("Editable combo box", ThemedBaseTest::editableComboBox, ".combo-box", ".text-field",
                        ".arrow-button", ".arrow"),
                flat("Choice box", ChoiceBox<String>::new, ".choice-box", ".arrow"),
                flat("Color picker", ColorPicker::new, ".color-picker", ".arrow"),
                flat("Date picker", DatePicker::new, ".date-picker", ".text-field", ".arrow-button", ".arrow"),
                flat("Radio button", () -> {
                    RadioButton radioButton = new RadioButton("Radio");
                    radioButton.setSelected(true);
                    return radioButton;
                }, ".radio"),
                flat("Spinner", Spinner<Integer>::new, ".increment-arrow", ".decrement-arrow"),
                flat("Spinner with the arrows on the right",
                        () -> styled(new Spinner<Integer>(), Spinner.STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL),
                        ".increment-arrow-button", ".decrement-arrow-button"),
                flat("Slider", Slider::new, ".track"),
                flat("Pagination", () -> new Pagination(10), ".number-button", ".left-arrow", ".right-arrow"),
                flat("Tab pane", () -> new TabPane(new Tab("Tab")), ".tab-down-button > .arrow"),
                flat("Tool bar", ThemedBaseTest::overflowToolBar, ".tool-bar-overflow-button > .arrow"));
    }
}
