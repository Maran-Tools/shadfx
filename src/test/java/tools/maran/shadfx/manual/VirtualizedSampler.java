package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.colors;
import static tools.maran.shadfx.manual.Samples.graphicCell;
import static tools.maran.shadfx.manual.Samples.items;
import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.section;
import static tools.maran.shadfx.manual.Samples.styled;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckBoxTreeItem;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.CheckBoxTreeCell;
import javafx.scene.control.cell.CheckBoxTreeTableCell;
import javafx.scene.control.cell.ChoiceBoxListCell;
import javafx.scene.control.cell.ChoiceBoxTableCell;
import javafx.scene.control.cell.ChoiceBoxTreeCell;
import javafx.scene.control.cell.ChoiceBoxTreeTableCell;
import javafx.scene.control.cell.ComboBoxListCell;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.ComboBoxTreeCell;
import javafx.scene.control.cell.ComboBoxTreeTableCell;
import javafx.scene.control.cell.ProgressBarTableCell;
import javafx.scene.control.cell.ProgressBarTreeTableCell;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.control.cell.TextFieldTreeCell;
import javafx.scene.control.cell.TextFieldTreeTableCell;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import tools.maran.shadfx.Styles;

/// Shows the list, tree, table and tree table views with their selection, cells and the controls in them.
///
/// @author Marius Hanl
final class VirtualizedSampler {

    private VirtualizedSampler() {
    }

    static ScrollPane view() {
        return page(section("Selection", selection()),
                section("Check box, choice box and combo box cells", checkBoxListView(), checkBoxTreeView(),
                        choiceBoxListView(), choiceBoxTreeView(), comboBoxListView(), comboBoxTreeView()),
                section("Controls in cells", controlListView(), controlTreeView(), controlTableView(),
                        controlTreeTableView(), controlComboBox()),
                section("Editors in cells, with the focus ring inside or around them",
                        cellListView(() -> new Spinner<Integer>(0, 10, 0)), cellListView(() -> {
                            ComboBox<String> comboBox = new ComboBox<>(items());
                            comboBox.setEditable(true);
                            return comboBox;
                        }), cellListView(DatePicker::new), cellListView(ColorPicker::new)),
                section("Empty", emptyListView(), emptyTreeView(), emptyTableView(), emptyTreeTableView(),
                        emptyComboBox()));
    }

    /// The views with the style classes, taller than their rows so the empty rows show.
    static Node[] variant(String... styleClasses) {
        return Stream.of(listView(), treeView(), tableView(), treeTableView())
                .map(view -> styled(view, "tall-sample"))
                .map(view -> styled(view, styleClasses))
                .toArray(Node[]::new);
    }

    private static Node[] selection() {
        ListView<String> listView = listView();
        listView.getSelectionModel().select(1);
        TreeView<String> treeView = treeView();
        treeView.getSelectionModel().select(1);
        return new Node[] { listView, treeView, tableView(), treeTableView(), horizontalListView() };
    }

    static ListView<String> listView() {
        return list(TextFieldListCell.forListView());
    }

    private static ListView<String> horizontalListView() {
        ListView<String> listView = styled(listView(), "horizontal-view-sample");
        listView.setOrientation(Orientation.HORIZONTAL);
        return listView;
    }

    private static ListView<String> list(Callback<ListView<String>, ListCell<String>> cellFactory) {
        ListView<String> listView = sample(new ListView<>(items()), "view-sample");
        listView.setEditable(true);
        listView.setCellFactory(cellFactory);
        return listView;
    }

    private static TreeView<String> tree(TreeItem<String> root,
            Callback<TreeView<String>, TreeCell<String>> cellFactory) {
        TreeView<String> treeView = sample(new TreeView<>(root), "view-sample");
        treeView.setEditable(true);
        treeView.setCellFactory(cellFactory);
        return treeView;
    }

    static TableView<String> tableView() {
        TableColumn<String, String> textColumn = new TableColumn<>("Text");
        textColumn.setCellValueFactory(values(SimpleStringProperty::new));
        textColumn.setCellFactory(TextFieldTableCell.forTableColumn());

        TableColumn<String, String> comboColumn = new TableColumn<>("Combo box");
        comboColumn.setCellValueFactory(values(SimpleStringProperty::new));
        comboColumn.setCellFactory(ComboBoxTableCell.forTableColumn(items()));

        TableColumn<String, Boolean> checkColumn = new TableColumn<>("Check box");
        checkColumn.setCellValueFactory(values(item -> new SimpleBooleanProperty(item.length() > 4)));
        checkColumn.setCellFactory(CheckBoxTableCell.forTableColumn(checkColumn));

        TableColumn<String, String> choiceColumn = new TableColumn<>("Choice box");
        choiceColumn.setCellValueFactory(values(SimpleStringProperty::new));
        choiceColumn.setCellFactory(ChoiceBoxTableCell.forTableColumn(items()));

        TableColumn<String, String> choicesColumn = new TableColumn<>("Choices");
        choicesColumn.getColumns().addAll(List.of(comboColumn, choiceColumn));

        TableColumn<String, Double> progressColumn = new TableColumn<>("Progress");
        progressColumn.setCellValueFactory(data -> new SimpleDoubleProperty(progress(data.getValue())).asObject());
        progressColumn.setCellFactory(ProgressBarTableCell.forTableColumn());

        TableView<String> tableView = sample(new TableView<>(items()), "table-sample");
        tableView.getColumns().addAll(List.of(textColumn, choicesColumn, checkColumn, progressColumn));
        tableView.getSelectionModel().select(1, textColumn);
        tableView.getSortOrder().add(textColumn);
        tableView.setEditable(true);
        tableView.setTableMenuButtonVisible(true);
        return tableView;
    }

    private static TreeView<String> treeView() {
        return tree(treeRoot(), TextFieldTreeCell.forTreeView());
    }

    private static TreeTableView<String> treeTableView() {
        TreeTableColumn<String, String> column = new TreeTableColumn<>("Name");
        column.setCellValueFactory(treeValues(item -> new SimpleStringProperty(item.getValue())));
        column.setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());

        TreeTableColumn<String, String> comboColumn = new TreeTableColumn<>("Combo box");
        comboColumn.setCellValueFactory(treeValues(item -> new SimpleStringProperty(item.getValue())));
        comboColumn.setCellFactory(ComboBoxTreeTableCell.forTreeTableColumn(items()));

        TreeTableColumn<String, String> choiceColumn = new TreeTableColumn<>("Choice box");
        choiceColumn.setCellValueFactory(treeValues(item -> new SimpleStringProperty(item.getValue())));
        choiceColumn.setCellFactory(ChoiceBoxTreeTableCell.forTreeTableColumn(items()));

        TreeTableColumn<String, String> choicesColumn = new TreeTableColumn<>("Choices");
        choicesColumn.getColumns().addAll(List.of(comboColumn, choiceColumn));

        TreeTableColumn<String, Number> lengthColumn = new TreeTableColumn<>("Length");
        lengthColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getValue().length()));

        TreeTableColumn<String, Boolean> checkColumn = new TreeTableColumn<>("Check box");
        checkColumn.setCellValueFactory(treeValues(item -> new SimpleBooleanProperty(item.getValue().length() > 4)));
        checkColumn.setCellFactory(CheckBoxTreeTableCell.forTreeTableColumn(checkColumn));

        TreeTableColumn<String, Double> progressColumn = new TreeTableColumn<>("Progress");
        progressColumn.setCellValueFactory(
                data -> new SimpleDoubleProperty(progress(data.getValue().getValue())).asObject());
        progressColumn.setCellFactory(ProgressBarTreeTableCell.forTreeTableColumn());

        TreeTableColumn<String, String> detailsColumn = new TreeTableColumn<>("Details");
        detailsColumn.getColumns().addAll(List.of(lengthColumn, checkColumn, progressColumn));

        TreeTableView<String> treeTableView = sample(new TreeTableView<>(treeRoot()), "table-sample");
        treeTableView.getColumns().addAll(List.of(column, choicesColumn, detailsColumn));
        treeTableView.getSelectionModel().select(1, column);
        treeTableView.getSortOrder().add(column);
        treeTableView.setEditable(true);
        treeTableView.setTableMenuButtonVisible(true);
        return treeTableView;
    }

    /// The property of each item, created once, so an edit stays.
    private static <T, P> Callback<T, P> perItem(Callback<T, P> property) {
        Map<T, P> properties = new HashMap<>();
        return item -> properties.computeIfAbsent(item, property::call);
    }

    private static <S, T> Callback<TableColumn.CellDataFeatures<S, T>, ObservableValue<T>> values(
            Callback<S, ObservableValue<T>> value) {
        Callback<S, ObservableValue<T>> values = perItem(value);
        return data -> values.call(data.getValue());
    }

    private static <S, T> Callback<TreeTableColumn.CellDataFeatures<S, T>, ObservableValue<T>> treeValues(
            Callback<TreeItem<S>, ObservableValue<T>> value) {
        Callback<TreeItem<S>, ObservableValue<T>> values = perItem(value);
        return data -> values.call(data.getValue());
    }

    /// The length of the item as the progress, so the bars differ.
    private static double progress(String item) {
        return item.length() / 8.0;
    }

    private static ListView<String> checkBoxListView() {
        return list(CheckBoxListCell.forListView(perItem(item -> new SimpleBooleanProperty(item.length() > 4))));
    }

    private static TreeView<String> checkBoxTreeView() {
        CheckBoxTreeItem<String> root = treeRoot(CheckBoxTreeItem::new);
        // Selects the root half, so it is indeterminate
        ((CheckBoxTreeItem<String>) root.getChildren().getFirst()).setSelected(true);
        return tree(root, CheckBoxTreeCell.forTreeView());
    }

    private static ListView<String> choiceBoxListView() {
        return list(ChoiceBoxListCell.forListView(items()));
    }

    private static TreeView<String> choiceBoxTreeView() {
        return tree(treeRoot(), ChoiceBoxTreeCell.forTreeView(items()));
    }

    private static ListView<String> comboBoxListView() {
        return list(ComboBoxListCell.forListView(items()));
    }

    private static TreeView<String> comboBoxTreeView() {
        return tree(treeRoot(), ComboBoxTreeCell.forTreeView(items()));
    }

    private static ListView<String> controlListView() {
        ListView<String> listView = sample(new ListView<>(items()), "wide-view-sample");
        listView.setCellFactory(_ -> graphicCell(new ListCell<>(), VirtualizedSampler::rowControls));
        listView.getSelectionModel().selectFirst();
        return listView;
    }

    private static TableView<String> controlTableView() {
        TableColumn<String, String> column = new TableColumn<>("Controls");
        column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
        column.setCellFactory(_ -> graphicCell(new TableCell<>(), VirtualizedSampler::controls));
        TableView<String> tableView = sample(new TableView<>(items()), "wide-view-sample");
        tableView.getColumns().add(column);
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableView.getSelectionModel().selectFirst();
        return tableView;
    }

    private static TreeView<String> controlTreeView() {
        TreeView<String> treeView = sample(new TreeView<>(treeRoot()), "wide-view-sample");
        treeView.setCellFactory(_ -> graphicCell(new TreeCell<>(), VirtualizedSampler::rowControls));
        treeView.getSelectionModel().select(1);
        return treeView;
    }

    private static TreeTableView<String> controlTreeTableView() {
        TreeTableColumn<String, String> column = new TreeTableColumn<>("Controls");
        column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getValue()));
        column.setCellFactory(_ -> graphicCell(new TreeTableCell<>(), VirtualizedSampler::controls));
        TreeTableView<String> treeTableView = sample(new TreeTableView<>(treeRoot()), "wide-view-sample");
        treeTableView.getColumns().add(column);
        treeTableView.setColumnResizePolicy(TreeTableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        treeTableView.getSelectionModel().select(1);
        return treeTableView;
    }

    /// The popup shows the selected item in a selected cell.
    private static ComboBox<String> controlComboBox() {
        ComboBox<String> comboBox = new ComboBox<>(items());
        comboBox.setCellFactory(_ -> graphicCell(new ListCell<>(), VirtualizedSampler::controls));
        comboBox.getSelectionModel().selectFirst();
        return comboBox;
    }

    /// The color classes and a link, which take the text color of a selected cell.
    private static HBox controls(String item) {
        HBox controls = styled(new HBox(new Label(item)), Styles.GAP_2);
        controls.getChildren().addAll(colors(Label::new));
        controls.getChildren().add(new Hyperlink("Link"));
        return controls;
    }

    /// The controls, and the controls with the primary or no fill of their own, which change on a focused selected row.
    /// Only in the list and tree, whose cells scroll, a table column would squeeze them.
    private static Node rowControls(String item) {
        ToggleButton toggleButton = new ToggleButton("Toggle");
        toggleButton.setSelected(true);
        HBox controls = styled(controls(item), "row-controls");
        controls.getChildren().addAll(new CheckBox("Check"), new RadioButton("Radio"), new TextField("Text"),
                styled(new HBox(new Label("Card"), new TextField("Text")), Styles.CARD, Styles.P_1, Styles.GAP_2),
                styled(new Button("Primary"), Styles.PRIMARY), styled(new Button("Ghost"), Styles.GHOST),
                styled(new MenuButton("Menu"), Styles.GHOST), styled(new ToggleButton("Ghost"), Styles.GHOST),
                toggleButton, new Slider(), new ProgressIndicator());
        return controls;
    }

    private static ListView<Integer> cellListView(Supplier<Control> control) {
        ListView<Integer> listView = sample(new ListView<>(FXCollections.observableArrayList(1, 2, 3, 4, 5)),
                "wide-view-sample");
        listView.setCellFactory(_ -> new ListCell<>() {
            private final Control graphic = control.get();

            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : graphic);
            }
        });
        return listView;
    }

    private static ListView<String> emptyListView() {
        ListView<String> listView = sample(new ListView<>(), "view-sample");
        listView.setPlaceholder(new Label("No items"));
        return listView;
    }

    /// Without a placeholder, unlike the other views.
    private static TreeView<String> emptyTreeView() {
        return sample(new TreeView<>(), "view-sample");
    }

    /// The popup shows the placeholder.
    private static ComboBox<String> emptyComboBox() {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.setPromptText("Empty");
        comboBox.setPlaceholder(new Label("No items"));
        return comboBox;
    }

    private static TableView<String> emptyTableView() {
        TableView<String> tableView = sample(new TableView<>(), "view-sample");
        tableView.getColumns().add(new TableColumn<>("Column"));
        return tableView;
    }

    private static TreeTableView<String> emptyTreeTableView() {
        TreeTableView<String> treeTableView = sample(new TreeTableView<>(), "view-sample");
        treeTableView.getColumns().add(new TreeTableColumn<>("Column"));
        return treeTableView;
    }

    private static <T extends ListView<?>> T sample(T view, String styleClass) {
        Samples.bindSelection(view.getSelectionModel());
        return styled(view, styleClass);
    }

    private static <T extends TreeView<?>> T sample(T view, String styleClass) {
        Samples.bindSelection(view.getSelectionModel());
        return styled(view, styleClass);
    }

    private static <T extends TableView<?>> T sample(T view, String styleClass) {
        Samples.bindSelection(view.getSelectionModel());
        return styled(view, styleClass);
    }

    private static <T extends TreeTableView<?>> T sample(T view, String styleClass) {
        Samples.bindSelection(view.getSelectionModel());
        return styled(view, styleClass);
    }

    private static TreeItem<String> treeRoot() {
        return treeRoot(TreeItem::new);
    }

    /// The root with the items, of which the first two have children, the first expanded.
    private static <T extends TreeItem<String>> T treeRoot(Function<String, T> item) {
        T root = item.apply("Root");
        root.setExpanded(true);
        items().forEach(value -> root.getChildren().add(item.apply(value)));
        root.getChildren().subList(0, 2).forEach(parent -> IntStream.rangeClosed(1, 3)
                .forEach(index -> parent.getChildren().add(item.apply(parent.getValue() + " " + index))));
        root.getChildren().getFirst().setExpanded(true);
        return root;
    }
}
