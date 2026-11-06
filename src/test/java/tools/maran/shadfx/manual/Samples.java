package tools.maran.shadfx.manual;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Stream;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Cell;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Separator;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.TableSelectionModel;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import tools.maran.shadfx.Styles;

/// The building blocks of the sampler views.
///
/// @author Marius Hanl
final class Samples {

    static final List<String> VARIANTS = List.of(Styles.PRIMARY, Styles.SECONDARY, Styles.OUTLINE, Styles.GHOST,
            Styles.DESTRUCTIVE);

    static final List<String> COLORS = List.of(Styles.PRIMARY, Styles.MUTED, Styles.DESTRUCTIVE);

    static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    private static final List<String> ITEMS = List.of("Alpha", "Beta", "Gamma", "Delta", "Epsilon", "Zeta", "Eta",
            "Theta");

    private Samples() {
    }

    static <T extends Node> T styled(T node, String... styleClasses) {
        node.getStyleClass().addAll(styleClasses);
        return node;
    }

    /// The scrollable content of a tab of the sampler.
    static ScrollPane page(Node... content) {
        ScrollPane scrollPane = new ScrollPane(styled(new VBox(content), "sampler-page"));
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    static Node section(String title, Node... nodes) {
        return block(title, wrapped(nodes));
    }

    /// The nodes side by side and wrapped, each at its own height instead of the one of the row.
    static FlowPane wrapped(Node... nodes) {
        for (Node node : nodes) {
            if (node instanceof Region region) {
                region.setMaxHeight(Region.USE_PREF_SIZE);
            }
        }
        return styled(new FlowPane(nodes), "section");
    }

    static Node named(String name, Node node) {
        return styled(new VBox(muted(name), node), "block");
    }

    static VBox block(String title, Node content) {
        return styled(new VBox(styled(new Label(title), "heading"), new Separator(), content), "block");
    }

    static void group(int selected, Toggle... toggles) {
        new ToggleGroup().getToggles().addAll(toggles);
        toggles[selected].setSelected(true);
    }

    /// A node per color class, named after it.
    static Node[] colors(Function<String, Node> node) {
        return COLORS.stream().map(color -> styled(node.apply("." + color), color)).toArray(Node[]::new);
    }

    /// The cell, which shows the graphic of its item.
    static <C extends Cell<String>> C graphicCell(C cell, Function<String, Node> graphic) {
        cell.itemProperty().subscribe(item -> cell.setGraphic(item == null ? null : graphic.apply(item)));
        return cell;
    }

    static String name(Enum<?> value) {
        return value.name().charAt(0) + value.name().substring(1).toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    static Button defaultButton(String text) {
        Button button = new Button(text);
        button.setDefaultButton(true);
        return button;
    }

    static Label bold(String text) {
        return styled(new Label(text), Styles.BOLD);
    }

    static Label muted(String text) {
        return styled(new Label(text), Styles.MUTED);
    }

    static SplitMenuButton splitMenuButton(String text, Node graphic, MenuItem... items) {
        SplitMenuButton splitMenuButton = new SplitMenuButton(items);
        splitMenuButton.setText(text);
        splitMenuButton.setGraphic(graphic);
        return splitMenuButton;
    }

    static void bindHighlights(Parent table) {
        List<Option> highlights = Stream.of(Option.values()).filter(option -> option.stylesheet() != null).toList();
        highlights.forEach(highlight -> highlight.activeProperty().subscribe(_ -> table.getStylesheets()
                .setAll(highlights.stream().filter(option -> option.activeProperty().get()).map(Option::stylesheet)
                        .toList())));
    }

    static void bindSelection(MultipleSelectionModel<?> selectionModel) {
        selectionModel.selectionModeProperty()
                .bind(Option.MULTIPLE_SELECTION.activeProperty()
                        .map(multiple -> multiple ? SelectionMode.MULTIPLE : SelectionMode.SINGLE));
    }

    /// Like [#bindSelection(MultipleSelectionModel)], also the cell selection of a table or tree table.
    static void bindSelection(TableSelectionModel<?> selectionModel) {
        bindSelection((MultipleSelectionModel<?>) selectionModel);
        selectionModel.cellSelectionEnabledProperty().bind(Option.CELL_SELECTION.activeProperty());
    }

    static ObservableList<String> items() {
        return FXCollections.observableArrayList(ITEMS);
    }
}
