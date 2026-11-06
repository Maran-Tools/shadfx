package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.DATE;
import static tools.maran.shadfx.manual.Samples.items;
import static tools.maran.shadfx.manual.Samples.named;
import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.section;
import static tools.maran.shadfx.manual.Samples.styled;

import java.time.LocalDate;
import java.time.chrono.HijrahChronology;
import java.util.stream.Stream;

import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

/// Shows the text inputs, pickers and spinners.
///
/// @author Marius Hanl
final class EditorSampler {

    private EditorSampler() {
    }

    static ScrollPane view() {
        return page(section("Text", text()),
                section("Pickers", pickers()),
                section("Non-editable", nonEditable()),
                section("Spinner arrows", spinners()),
                // Near the end, as Tab inserts a tab into an editable text area instead of moving the focus on
                section("Text area", textAreas()));
    }

    static TextArea textArea(boolean editable) {
        TextArea textArea = styled(new TextArea((editable ? "Text area" : "Non-editable")
                + "\nwith\nmultiple\nlines\nto\nget\nscroll\nbars\nand a line wider than the text area"),
                "container-sample");
        textArea.setEditable(editable);
        return textArea;
    }

    private static Node[] textAreas() {
        return new Node[] { textArea(true), textArea(false), promptTextArea() };
    }

    private static TextArea promptTextArea() {
        TextArea textArea = styled(new TextArea(), "container-sample");
        textArea.setPromptText("Prompt text");
        return textArea;
    }

    private static Node[] text() {
        // The text class of Modena enables LCD text, as in a label
        return new Node[] { new Label("Label"), new Text("Text (Grayscale)"), styled(new Text("Text (LCD)"), "text"),
                new TextField("Text field"), prompt(), password() };
    }

    private static TextField prompt() {
        TextField prompt = new TextField();
        prompt.setPromptText("Prompt text");
        return prompt;
    }

    private static PasswordField password() {
        PasswordField password = new PasswordField();
        password.setText("Password");
        return password;
    }

    private static Node[] nonEditable() {
        TextField textField = new TextField("Non-editable");
        textField.setEditable(false);

        DatePicker datePicker = new DatePicker(DATE);
        datePicker.setEditable(false);

        Spinner<Integer> spinner = new Spinner<>(0, 100, 50);
        spinner.setEditable(false);

        return new Node[] { textField, datePicker, spinner };
    }

    /// The default arrows and the other positions. The arrows side by side are 24 px pointer targets, stacked they are
    /// not.
    private static Node[] spinners() {
        return Stream.concat(Stream.of(named("Default", spinner())),
                        Stream.of(Spinner.STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL,
                                        Spinner.STYLE_CLASS_ARROWS_ON_LEFT_VERTICAL,
                                        Spinner.STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL,
                                        Spinner.STYLE_CLASS_SPLIT_ARROWS_VERTICAL,
                                        Spinner.STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL)
                                .map(styleClass -> named(styleClass, styled(spinner(), styleClass))))
                .toArray(Node[]::new);
    }

    private static Spinner<Integer> spinner() {
        Spinner<Integer> spinner = new Spinner<>(0, 100, 50);
        spinner.setEditable(true);
        return spinner;
    }

    private static Node[] pickers() {
        ComboBox<String> comboBox = new ComboBox<>(items());
        comboBox.getSelectionModel().selectFirst();

        ComboBox<String> promptComboBox = new ComboBox<>(items());
        promptComboBox.setPromptText("Prompt text");

        ComboBox<String> editableComboBox = new ComboBox<>(items());
        editableComboBox.setEditable(true);
        editableComboBox.setPromptText("Editable");

        ChoiceBox<String> choiceBox = new ChoiceBox<>(items());
        choiceBox.getSelectionModel().selectFirst();

        DatePicker promptDatePicker = new DatePicker();
        promptDatePicker.setPromptText("Prompt text");

        DatePicker weekNumbersDatePicker = new DatePicker(DATE);
        weekNumbersDatePicker.setShowWeekNumbers(true);

        DatePicker hijrahDatePicker = new DatePicker(DATE);
        hijrahDatePicker.setChronology(HijrahChronology.INSTANCE);

        DatePicker weekdaysDatePicker = new DatePicker(DATE);
        weekdaysDatePicker.setDayCellFactory(_ -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.getDayOfWeek().getValue() > 5);
            }
        });

        return new Node[] {
                comboBox, promptComboBox, editableComboBox, choiceBox,
                new DatePicker(DATE), promptDatePicker, named("Week numbers", weekNumbersDatePicker),
                hijrahDatePicker, named("Weekends disabled", weekdaysDatePicker),
                named("Color picker", new ColorPicker()),
                named(ColorPicker.STYLE_CLASS_BUTTON, styled(new ColorPicker(), ColorPicker.STYLE_CLASS_BUTTON)),
                named(ColorPicker.STYLE_CLASS_SPLIT_BUTTON,
                        styled(new ColorPicker(), ColorPicker.STYLE_CLASS_SPLIT_BUTTON))
        };
    }
}
