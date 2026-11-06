package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.COLORS;
import static tools.maran.shadfx.manual.Samples.VARIANTS;
import static tools.maran.shadfx.manual.Samples.group;
import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.section;
import static tools.maran.shadfx.manual.Samples.splitMenuButton;
import static tools.maran.shadfx.manual.Samples.styled;

import java.util.Iterator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TreeItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import tools.maran.extendedtable.tableview.ExtendedTableView;
import tools.maran.extendedtable.tableview.cell.ComboBoxTableCell;
import tools.maran.extendedtable.tableview.cell.ExtendedTableCell;
import tools.maran.extendedtable.tableview.cell.GenericTextAreaTableCell;
import tools.maran.extendedtable.tableview.column.CheckBoxTableColumn;
import tools.maran.extendedtable.tableview.column.DoubleTableColumn;
import tools.maran.extendedtable.tableview.column.GenericTableColumn;
import tools.maran.extendedtable.tableview.column.IntegerTableColumn;
import tools.maran.extendedtable.tableview.column.StringTableColumn;
import tools.maran.extendedtable.treetableview.ExtendedTreeTableView;
import tools.maran.extendedtable.treetableview.cell.ComboBoxTreeTableCell;
import tools.maran.extendedtable.treetableview.cell.ExtendedTreeTableCell;
import tools.maran.extendedtable.treetableview.cell.GenericTextAreaTreeTableCell;
import tools.maran.extendedtable.treetableview.column.CheckBoxTreeTableColumn;
import tools.maran.extendedtable.treetableview.column.DoubleTreeTableColumn;
import tools.maran.extendedtable.treetableview.column.GenericTreeTableColumn;
import tools.maran.extendedtable.treetableview.column.IntegerTreeTableColumn;
import tools.maran.extendedtable.treetableview.column.StringTreeTableColumn;
import tools.maran.extendedtable.treetableview.row.ExtendedTreeTableRow;
import tools.maran.shadfx.Styles;
import tools.maran.svgnode.SvgNode;

/// Shows the `SvgNode` and the `ExtendedTableView` and `ExtendedTreeTableView` of Maran Tools with the theme. The svg
/// nodes in controls have the size of the text.
///
/// @author Marius Hanl
final class LibrarySampler {

    private static final String HOME = "M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z";
    private static final String ADD = "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z";
    private static final String EDIT = "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 "
            + "0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z";
    private static final String DELETE = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12z"
            + "M19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";
    private static final String STAR = "M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 "
            + "4.73L5.82 21z";

    private static final double GRAPHIC_SIZE = 16;

    private static final List<String> DEPARTMENTS = List.of("Engineering", "Sales", "Support");

    private static final List<String> ROLES = List.of("Lead", "Senior", "Junior");

    private static final int PERSONS = 200;

    private LibrarySampler() {
    }

    static ScrollPane svgNodes() {
        return page(section("Svg nodes", coloredSvgNodes()), section("Svg nodes in buttons", svgNodeButtons()),
                section("Svg nodes in controls", svgNodeControls()));
    }

    /// Side by side in a split pane, whose divider resizes them, e.g. to test the navigation when they scroll.
    static ScrollPane extendedTables() {
        SplitPane splitPane = new SplitPane(tableView(), treeTableView());
        VBox.setVgrow(splitPane, Priority.ALWAYS);
        ScrollPane page = page(splitPane);
        page.setFitToHeight(true);
        return page;
    }

    private static Node[] coloredSvgNodes() {
        Stream<Node> colors = COLORS.stream().map(color -> styled(new SvgNode(STAR), color));
        return Stream.concat(Stream.of(new SvgNode(HOME)), colors).toArray(Node[]::new);
    }

    /// Every variant with an svg node, which takes the text color of its button.
    private static Node[] svgNodeButtons() {
        Stream<Node> buttons = VARIANTS.stream()
                .map(variant -> styled(new Button(variant, svgNode(ADD)), variant));
        Stream<Node> menuButtons = VARIANTS.stream().map(variant -> styled(
                new MenuButton(variant, svgNode(EDIT), new MenuItem("Item", svgNode(HOME))), variant));
        Stream<Node> splitMenuButtons = VARIANTS.stream().map(variant -> styled(
                splitMenuButton(variant, svgNode(DELETE), new MenuItem("Item", svgNode(HOME))), variant));
        return Stream.of(buttons, menuButtons, splitMenuButtons).flatMap(stream -> stream).toArray(Node[]::new);
    }

    private static Node[] svgNodeControls() {
        ToggleButton[] toggles = { styled(new ToggleButton(null, svgNode(HOME)), Styles.GHOST),
                styled(new ToggleButton(null, svgNode(STAR)), Styles.GHOST) };
        group(0, toggles);
        ToolBar toolBar = new ToolBar(styled(new Button(null, svgNode(ADD)), Styles.GHOST),
                styled(new Button(null, svgNode(EDIT)), Styles.GHOST),
                styled(new Button(null, svgNode(DELETE)), Styles.GHOST), toggles[0], toggles[1]);

        ToggleButton toggle = new ToggleButton("Toggle", svgNode(STAR));
        ToggleButton selected = new ToggleButton("Selected", svgNode(STAR));
        selected.setSelected(true);

        MenuButton menuButton = new MenuButton("Menu", null, new MenuItem("Item", svgNode(HOME)),
                new CustomMenuItem(new Label("Custom item", svgNode(STAR))));
        MenuBar menuBar = new MenuBar(new Menu("Menu", svgNode(HOME), new MenuItem("Item", svgNode(STAR))));

        CheckBox checkBox = new CheckBox("Check");
        checkBox.setGraphic(svgNode(STAR));
        RadioButton radioButton = new RadioButton("Radio");
        radioButton.setGraphic(svgNode(STAR));

        ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList(DEPARTMENTS));
        comboBox.setCellFactory(_ -> svgNodeCell());
        comboBox.setButtonCell(svgNodeCell());
        comboBox.getSelectionModel().selectFirst();

        Button tooltip = new Button("Tooltip");
        tooltip.setTooltip(new Tooltip("Tooltip"));
        tooltip.getTooltip().setGraphic(svgNode(STAR));

        Tab home = new Tab("Home", new Label("Content"));
        home.setGraphic(svgNode(HOME));
        Tab star = new Tab("Star", new Label("Content"));
        star.setGraphic(svgNode(STAR));
        TabPane tabPane = styled(new TabPane(home, star), "container-sample");

        TitledPane titledPane = new TitledPane("Titled pane", new Label("Content"));
        titledPane.setGraphic(svgNode(HOME));

        // The svg nodes and the link take the text color of a selected cell, the button keeps its own
        ListView<String> listView = styled(new ListView<>(Samples.items()), "wide-view-sample");
        listView.setCellFactory(_ -> Samples.graphicCell(new ListCell<>(), item -> styled(new HBox(
                new Label(item, svgNode(HOME)), styled(new Label("Muted", svgNode(STAR)), Styles.MUTED),
                new Hyperlink("Link", svgNode(EDIT)), new Button(null, svgNode(DELETE))), Styles.GAP_2)));
        listView.getSelectionModel().selectFirst();
        Samples.bindSelection(listView.getSelectionModel());

        return new Node[] { toolBar, toggle, selected, new Label("Label", svgNode(HOME)),
                styled(new Label("Muted", svgNode(HOME)), Styles.MUTED),
                new Hyperlink("Hyperlink", svgNode(EDIT)), menuButton, menuBar, checkBox, radioButton, comboBox,
                tooltip, tabPane, titledPane, listView };
    }

    private static ListCell<String> svgNodeCell() {
        ListCell<String> cell = Samples.graphicCell(new ListCell<>(), _ -> svgNode(STAR));
        cell.textProperty().bind(cell.itemProperty());
        return cell;
    }

    /// As large as the text beside it, the default of 24 px makes a control taller.
    private static SvgNode svgNode(String path) {
        return new SvgNode(path, GRAPHIC_SIZE);
    }

    /// Editable except the names, with validation, a header, a fixed column and a filter per column.
    private static Node tableView() {
        ExtendedTableView<Person> tableView = new ExtendedTableView<>();
        tableView.setEditable(true);
        tableView.setValidationEnabled(true);
        tableView.setHeaderText("Persons");
        tableView.setFixedColumnCount(1);
        tableView.setTableMenuButtonVisible(true);
        Samples.bindSelection(tableView.getSelectionModel());
        Samples.bindHighlights(tableView);
        Button add = new Button("Add", svgNode(ADD));
        add.setOnAction(_ -> tableView.getBackingItems().add(new Person(tableView.getBackingItems().size())));
        tableView.getHeaderButtons().add(add);

        StringTableColumn<Person> name = new StringTableColumn<>("Name");
        name.setReadFunction(person -> person.name);
        name.setEditable(false);

        IntegerTableColumn<Person> age = new IntegerTableColumn<>("Age");
        age.setReadFunction(person -> person.age);
        age.setWriteFunction((person, value) -> person.age = value);
        age.setValidator(value -> value != null && value >= 18 && value <= 67);

        DoubleTableColumn<Person> salary = new DoubleTableColumn<>("Salary");
        salary.setReadFunction(person -> person.salary);
        salary.setWriteFunction((person, value) -> person.salary = value);

        GenericTableColumn<Person, String> department = new GenericTableColumn<>("Department") {
            @Override
            protected ExtendedTableCell<Person, String> createTableCell() {
                ComboBoxTableCell<Person, String> cell = new ComboBoxTableCell<>(
                        FXCollections.observableArrayList(DEPARTMENTS));
                cell.setReadFunction(value -> value);
                return cell;
            }
        };
        department.setReadFunction(person -> person.department);
        department.setWriteFunction((person, value) -> person.department = value);
        department.setToStringConverter(value -> value);
        department.setFromStringConverter(value -> value);

        CheckBoxTableColumn<Person> active = new CheckBoxTableColumn<>("Active");
        active.setReadFunction(person -> person.active);
        active.setWriteFunction((person, value) -> person.active = value);

        // Ctrl+Enter commits the text area
        StringTableColumn<Person> note = new StringTableColumn<>("Note") {
            @Override
            protected ExtendedTableCell<Person, String> createTableCell() {
                GenericTextAreaTableCell<Person, String> cell = new GenericTextAreaTableCell<>();
                cell.setReadFunction(value -> value);
                cell.setWriteFunction(value -> value);
                return cell;
            }
        };
        note.setReadFunction(person -> person.note);
        note.setWriteFunction((person, value) -> person.note = value);

        tableView.getColumns().addAll(List.of(name, age, salary, department, active, note));
        tableView.setItems(FXCollections.observableArrayList(persons()));
        return tableView;
    }

    /// The departments with their persons and the persons these lead, with tree lines. Departments are not editable.
    private static Node treeTableView() {
        ExtendedTreeTableView<Person> treeTableView = new ExtendedTreeTableView<>();
        treeTableView.setEditable(true);
        treeTableView.setValidationEnabled(true);
        treeTableView.setHeaderText("Departments");
        treeTableView.setFixedColumnCount(1);
        treeTableView.setTableMenuButtonVisible(true);
        Samples.bindSelection(treeTableView.getSelectionModel());
        Samples.bindHighlights(treeTableView);
        treeTableView.setShowTreeLines(true);
        treeTableView.setRowFactory(_ -> new ExtendedTreeTableRow<>() {
            @Override
            protected void updateItem(Person person, boolean empty) {
                super.updateItem(person, empty);
                setEditable(person != null && person.department != null);
            }
        });
        Button add = new Button("Add", svgNode(ADD));
        add.setOnAction(_ -> treeTableView.getBackingItems().add(new TreeItem<>(
                new Person("Department " + (treeTableView.getBackingItems().size() + 1)))));
        treeTableView.getHeaderButtons().add(add);

        StringTreeTableColumn<Person> name = new StringTreeTableColumn<>("Name");
        // Fits the deepest level
        name.setPrefWidth(180);
        name.setReadFunction(person -> person.name);
        name.setEditable(false);

        IntegerTreeTableColumn<Person> age = new IntegerTreeTableColumn<>("Age");
        age.setReadFunction(person -> person.age);
        age.setWriteFunction((person, value) -> person.age = value);
        age.setValidator(value -> value != null && value >= 18 && value <= 67);

        DoubleTreeTableColumn<Person> salary = new DoubleTreeTableColumn<>("Salary");
        salary.setReadFunction(person -> person.salary);
        salary.setWriteFunction((person, value) -> person.salary = value);

        GenericTreeTableColumn<Person, String> role = new GenericTreeTableColumn<>("Role") {
            @Override
            protected ExtendedTreeTableCell<Person, String> createTreeTableCell() {
                ComboBoxTreeTableCell<Person, String> cell = new ComboBoxTreeTableCell<>(
                        FXCollections.observableArrayList(ROLES));
                cell.setReadFunction(value -> value);
                return cell;
            }
        };
        role.setReadFunction(person -> person.role);
        role.setWriteFunction((person, value) -> person.role = value);
        role.setToStringConverter(value -> value);
        role.setFromStringConverter(value -> value);

        CheckBoxTreeTableColumn<Person> active = new CheckBoxTreeTableColumn<>("Active");
        active.setReadFunction(person -> person.active);
        active.setWriteFunction((person, value) -> person.active = value);

        // Ctrl+Enter commits the text area
        StringTreeTableColumn<Person> note = new StringTreeTableColumn<>("Note") {
            @Override
            protected ExtendedTreeTableCell<Person, String> createTreeTableCell() {
                GenericTextAreaTreeTableCell<Person, String> cell = new GenericTextAreaTreeTableCell<>();
                cell.setReadFunction(value -> value);
                cell.setWriteFunction(value -> value);
                return cell;
            }
        };
        note.setReadFunction(person -> person.note);
        note.setWriteFunction((person, value) -> person.note = value);

        List<Person> persons = persons();
        List<TreeItem<Person>> departments = DEPARTMENTS.stream().map(department -> {
            Iterator<Person> members = persons.stream()
                    .filter(person -> person.department.equals(department))
                    .iterator();
            TreeItem<Person> item = new TreeItem<>(new Person(department));
            addChildren(item, members, 4);
            // Only the first department is nested six levels deep
            int levels = department.equals(DEPARTMENTS.getFirst()) ? 6 : 3;
            TreeItem<Person> parent = item;
            for (int level = 3; level <= levels; level++) {
                parent = parent.getChildren().getFirst();
                parent.getValue().role = ROLES.getFirst();
                addChildren(parent, members, 2);
            }
            return item;
        }).toList();

        treeTableView.getColumns().addAll(List.of(name, age, salary, role, active, note));
        treeTableView.setItems(FXCollections.observableArrayList(departments));
        return treeTableView;
    }

    private static void addChildren(TreeItem<Person> parent, Iterator<Person> persons, int count) {
        for (int i = 0; i < count; i++) {
            parent.getChildren().add(new TreeItem<>(persons.next()));
        }
        parent.setExpanded(true);
    }

    private static List<Person> persons() {
        return IntStream.range(0, PERSONS).mapToObj(Person::new).toList();
    }

    private static final class Person {

        private final String name;
        private Integer age;
        private Double salary;
        private String department;
        private String role;
        private Boolean active;
        private String note;

        private Person(String name) {
            this.name = name;
            active = true;
        }

        private Person(int index) {
            name = "Person " + (index + 1);
            age = 15 + index * 7 % 50;
            salary = 40_000.0 + index * 1_375 % 60_000;
            department = DEPARTMENTS.get(index % DEPARTMENTS.size());
            role = ROLES.get(1 + index % 2);
            active = index % 4 != 0;
            note = "Line 1\nLine 2";
        }
    }
}
