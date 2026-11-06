package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.VARIANTS;
import static tools.maran.shadfx.manual.Samples.bold;
import static tools.maran.shadfx.manual.Samples.colors;
import static tools.maran.shadfx.manual.Samples.defaultButton;
import static tools.maran.shadfx.manual.Samples.group;
import static tools.maran.shadfx.manual.Samples.items;
import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.section;
import static tools.maran.shadfx.manual.Samples.styled;

import java.util.function.Function;
import java.util.stream.Stream;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import tools.maran.shadfx.Styles;

/// Shows the button, menu button, split menu button and toggle button variants, the button groups, the cards, the
/// color classes and the bordered and striped views of the theme.
///
/// @author Marius Hanl
final class VariantSampler {

    private VariantSampler() {
    }

    static ScrollPane view() {
        return page(section("Button variants", variants(Button::new)),
                section("Default button variants", variants(Samples::defaultButton)),
                section("Menu button variants", variants(VariantSampler::menuButton)),
                section("Split menu button variants", variants(VariantSampler::splitMenuButton)),
                section("Ghost toggle buttons", ghostToggles()),
                section("Button groups", buttonGroups()),
                section("Icons, a text or label as the graphic", graphics()),
                section("Color classes on labels", colors(Label::new)),
                section("Color classes on texts", colors(Text::new)),
                section("Color classes on check boxes, radio buttons, links and titled panes, which color their text",
                        concat(colors(CheckBox::new), colors(RadioButton::new), colors(Hyperlink::new),
                                colors(text -> new TitledPane(text, new Label("Content"))))),
                section("Color classes on controls that keep their colors",
                        concat(colors(ToggleButton::new), colors(TextField::new),
                                colors(VariantSampler::comboBox), colors(VariantSampler::choiceBox),
                                colors(_ -> new ColorPicker()))),
                section("Card", cards()), section("Bordered", VirtualizedSampler.variant(Styles.BORDERED)),
                section("Striped", VirtualizedSampler.variant(Styles.STRIPED)),
                section("Bordered and striped", VirtualizedSampler.variant(Styles.BORDERED, Styles.STRIPED)));
    }

    private static Node[] concat(Node[]... nodes) {
        return Stream.of(nodes).flatMap(Stream::of).toArray(Node[]::new);
    }

    private static Node menuButton(String text) {
        return new MenuButton(text, null, new MenuItem("Item"));
    }

    private static Node splitMenuButton(String text) {
        return Samples.splitMenuButton(text, null, new MenuItem("Item"));
    }

    private static Node[] ghostToggles() {
        ToggleButton[] toggles = Stream.of("Day", "Week", "Month")
                .map(text -> styled(new ToggleButton(text), Styles.GHOST))
                .toArray(ToggleButton[]::new);
        group(1, toggles);
        return toggles;
    }

    /// A label or a text in a button has its text color.
    private static Node[] graphics() {
        return Stream.concat(
                VARIANTS.stream().map(variant -> styled(new Button(variant, new Text("★")), variant)),
                Stream.of(Styles.GHOST, Styles.OUTLINE)
                        .map(variant -> styled(new Button(variant, new Label("★")), variant)))
                .toArray(Node[]::new);
    }

    private static Node[] variants(Function<String, Node> button) {
        return VARIANTS.stream().map(variant -> styled(button.apply(variant), variant)).toArray(Node[]::new);
    }

    private static Node[] buttonGroups() {
        ToggleButton[] alignments = { new ToggleButton("Left"), new ToggleButton("Center"),
                new ToggleButton("Right") };
        group(0, alignments);

        Stream<Node> groups = Stream.of(
                buttonGroup(new Button("First"), new Button("Middle"), new Button("Middle"), new Button("Last")),
                buttonGroup(alignments),
                buttonGroup(new Button("First"), new Button("Last")),
                buttonGroup(new Button("Only")),
                buttonGroup(new Button("Cancel"), defaultButton("Save")),
                buttonGroup(Samples.splitMenuButton("Run", null, new MenuItem("Debug")), new Button("Stop"),
                        new MenuButton("More", null, new MenuItem("Item"))));
        // The seams between the buttons of a variant
        Stream<Node> variants = VARIANTS.stream().map(variant -> buttonGroup(styled(new Button("First"), variant),
                styled(new Button("Middle"), variant), styled(new Button("Last"), variant)));
        return Stream.of(groups, variants, Stream.of(pills())).flatMap(stream -> stream).toArray(Node[]::new);
    }

    private static HBox buttonGroup(Node... nodes) {
        return styled(new HBox(nodes), Styles.BUTTON_GROUP);
    }

    /// The style classes of Modena for joined toggle buttons and buttons.
    private static Node[] pills() {
        ToggleButton[] toggles = { styled(new ToggleButton("Left pill"), "left-pill"),
                styled(new ToggleButton("Center pill"), "center-pill"),
                styled(new ToggleButton("Right pill"), "right-pill") };
        group(1, toggles);
        HBox buttons = new HBox(styled(new Button("Left pill"), "left-pill"),
                styled(new Button("Center pill"), "center-pill"), styled(new Button("Right pill"), "right-pill"));
        return new Node[] { new HBox(toggles), buttons };
    }

    private static Node[] cards() {
        VBox vBox = styled(new VBox(bold("VBox"), new Label("Content below each other"), new Button("Action")),
                Styles.CARD, Styles.GAP_1);
        HBox hBox = styled(new HBox(bold("HBox"), new Label("Content side by side"), new Button("Action")),
                Styles.CARD, Styles.GAP_2);
        hBox.setAlignment(Pos.CENTER_LEFT);
        StackPane stackPane = styled(new StackPane(bold("StackPane")), Styles.CARD);
        GridPane gridPane = styled(new GridPane(), Styles.CARD, Styles.GAP_2);
        gridPane.addRow(0, bold("GridPane"), new Label("Rows"));
        gridPane.addRow(1, new Label("and"), new Label("columns"));
        ListView<String> list = styled(new ListView<>(items()), Styles.STRIPED, "view-sample");
        Samples.bindSelection(list.getSelectionModel());
        VBox controls = styled(new VBox(bold("Controls"), new TextField(), list), Styles.CARD, Styles.GAP_2);
        VBox padded = styled(new VBox(bold("p-2"), new Label("The padding class over the one of the card")),
                Styles.CARD, Styles.P_2, Styles.GAP_1);
        return new Node[] { vBox, hBox, stackPane, gridPane, controls, padded };
    }

    private static ComboBox<String> comboBox(String text) {
        ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList(text));
        comboBox.setValue(text);
        return comboBox;
    }

    private static ChoiceBox<String> choiceBox(String text) {
        ChoiceBox<String> choiceBox = new ChoiceBox<>(FXCollections.observableArrayList(text));
        choiceBox.setValue(text);
        return choiceBox;
    }
}
