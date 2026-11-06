package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckBoxTreeItem;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Pagination;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Skin;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.control.cell.CheckBoxTreeCell;
import javafx.scene.control.skin.TableViewSkin;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests for the disabled state. JavaFX disables the parts with their control or chart and multiplies their
/// opacity, so a part that is dimmed on its own must not be dimmed a second time.
///
/// @author Marius Hanl
class DisabledTest extends ThemedBaseTest {

    @DisplayName("The check box of a table that is not editable is not dimmed, as in Modena")
    @Test
    void testCheckBoxOfANotEditableTableIsNotDimmed() {
        runOnFxThread(() -> {
            TableView<String> table = checkBoxTable(false, "One");
            TreeTableView<String> treeTable = checkBoxTreeTable(false, "Root", "Child");
            stage(ColorScheme.LIGHT, new VBox(table, treeTable));

            for (Control view : List.of(table, treeTable)) {
                Node checkBox = view.lookup(".check-box");
                assertTrue(checkBox.isDisabled());
                assertEquals(1, checkBox.getOpacity());
            }
        });
    }

    @DisplayName("A disabled control is dimmed to 50%, none of its parts a second time")
    @ParameterizedTest
    @MethodSource("controls")
    void testDisabledControlIsDimmedOnce(Supplier<Region> control) {
        runOnFxThread(() -> {
            Region disabled = control.get();
            disabled.setDisable(true);
            stage(ColorScheme.LIGHT, disabled);

            assertDimmedOnce(disabled);
        });
    }

    /// Their tab pane and tool bar are not dimmed, only their other parts.
    @DisplayName("The menu buttons of a disabled tab pane and tool bar are dimmed to 50%")
    @Test
    void testDisabledMenuButtonsAreDimmed() {
        runOnFxThread(() -> {
            TabPane tabPane = overflowTabPane();
            ToolBar toolBar = overflowToolBar();
            for (Control control : List.of(tabPane, toolBar)) {
                control.setDisable(true);
            }
            stage(ColorScheme.LIGHT, new VBox(tabPane, toolBar));

            List<Node> buttons = List.of(tabPane.lookup(".tab-down-button"),
                    toolBar.lookup(".tool-bar-overflow-button"));
            for (Node button : buttons) {
                double opacity = Stream.iterate(button, Objects::nonNull, Node::getParent)
                        .mapToDouble(Node::getOpacity)
                        .reduce(1, (a, b) -> a * b);
                assertEquals(0.5, opacity, EPS, button::toString);
            }
        });
    }

    @DisplayName("Disabled menu items and date cells are dimmed to 50%, none of their parts a second time")
    @ParameterizedTest
    @MethodSource("popupControls")
    void testDisabledPopupItemIsDimmedOnce(Supplier<Control> control, String selector) {
        runOnFxThread(() -> {
            Parent popup = showPopup(ColorScheme.LIGHT, control.get());

            assertDimmedOnce(popup.lookup(selector));
        });
    }

    @DisplayName("A disabled tab of an enabled tab pane is dimmed to 50%, none of its parts a second time")
    @Test
    void testDisabledTabIsDimmedOnce() {
        runOnFxThread(() -> {
            Tab disabled = new Tab("Disabled");
            disabled.setDisable(true);
            TabPane tabPane = new TabPane(new Tab("Tab"), disabled);
            stage(ColorScheme.LIGHT, tabPane);

            assertDimmedOnce(tabPane.lookup(".tab:disabled"));
        });
    }

    private static void assertDimmedOnce(Node node) {
        Map<Node, Double> opacities = new HashMap<>();
        collectOpacities(node, 1, opacities);
        Map.Entry<Node, Double> dimmest = opacities.entrySet().stream()
                .min(Comparator.comparingDouble(Map.Entry::getValue))
                .orElseThrow();

        assertEquals(0.5, dimmest.getValue(), EPS, () -> dimmest.getKey().toString());
        // Not left undimmed under a dimmed frame
        opacities.forEach((child, opacity) -> {
            if (paints(child)) {
                assertEquals(0.5, opacity, EPS, child::toString);
            }
        });
    }

    /// Collects the opacity each node is drawn with, which is its own multiplied with the one of its parents. Not of
    /// hidden nodes like the caret, and of nodes without a size like the popup list of a combo box.
    private static void collectOpacities(Node node, double parentOpacity, Map<Node, Double> opacities) {
        Bounds bounds = node.getLayoutBounds();
        if (!node.isVisible() || node.getOpacity() == 0 || bounds.getWidth() == 0 || bounds.getHeight() == 0) {
            return;
        }
        double opacity = parentOpacity * node.getOpacity();
        opacities.put(node, opacity);
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                collectOpacities(child, opacity, opacities);
            }
        }
    }

    private static ComboBox<String> comboBox(boolean editable) {
        ComboBox<String> comboBox = new ComboBox<>(items());
        comboBox.setEditable(editable);
        comboBox.setValue("Item 0");
        return comboBox;
    }

    private static Arguments control(String name, Supplier<Region> control) {
        return argumentSet(name, control);
    }

    private static Stream<Arguments> controls() {
        return Stream.of(
                control("Button", () -> new Button("Button")),
                control("Button with a label as the graphic", () -> new Button("Button", new Label("Graphic"))),
                control("Toggle button", () -> new ToggleButton("Toggle")),
                control("Toggle button with a label as the graphic",
                        () -> new ToggleButton("Toggle", new Label("Graphic"))),
                control("Menu button", () -> new MenuButton("Menu")),
                control("Split menu button", () -> {
                    SplitMenuButton splitMenuButton = new SplitMenuButton();
                    splitMenuButton.setText("Split");
                    return splitMenuButton;
                }),
                control("Check box", () -> new CheckBox("Check")),
                control("Check box with a label as the graphic", () -> {
                    CheckBox checkBox = new CheckBox("Check");
                    checkBox.setGraphic(new Label("Graphic"));
                    return checkBox;
                }),
                control("Radio button", () -> new RadioButton("Radio")),
                control("Radio button with a label as the graphic", () -> {
                    RadioButton radioButton = new RadioButton("Radio");
                    radioButton.setGraphic(new Label("Graphic"));
                    return radioButton;
                }),
                control("Hyperlink", () -> new Hyperlink("Hyperlink")),
                control("Hyperlink with a label as the graphic",
                        () -> new Hyperlink("Hyperlink", new Label("Graphic"))),
                control("Label", () -> new Label("Label")),
                control("Label with a hyperlink as the graphic", () -> new Label("Label", new Hyperlink("Link"))),
                control("Text field", () -> new TextField("Text")),
                control("Password field", PasswordField::new),
                control("Text area", () -> new TextArea("Text\n".repeat(100))),
                control("Combo box", () -> comboBox(false)),
                control("Editable combo box", () -> comboBox(true)),
                control("Choice box", () -> {
                    ChoiceBox<String> choiceBox = new ChoiceBox<>(items());
                    choiceBox.setValue("Item 0");
                    return choiceBox;
                }),
                control("Color picker", ColorPicker::new),
                control("Color picker button", () -> styled(new ColorPicker(), ColorPicker.STYLE_CLASS_BUTTON)),
                control("Color picker split button",
                        () -> styled(new ColorPicker(), ColorPicker.STYLE_CLASS_SPLIT_BUTTON)),
                control("Date picker", () -> new DatePicker(DATE)),
                control("Spinner", () -> new Spinner<Integer>(0, 10, 5)),
                control("Slider", () -> {
                    Slider slider = new Slider();
                    slider.setShowTickLabels(true);
                    slider.setShowTickMarks(true);
                    return slider;
                }),
                control("Progress bar", () -> new ProgressBar(0.5)),
                control("Progress indicator", () -> new ProgressIndicator(0.5)),
                control("Indeterminate progress indicator", ProgressIndicator::new),
                control("Scroll bar", ScrollBar::new),
                control("Scroll pane", () -> new ScrollPane(new Label("Label"))),
                control("List view", () -> selectFirst(new ListView<>(items()))),
                control("List view with check boxes", () -> {
                    ListView<String> listView = new ListView<>(items());
                    listView.setCellFactory(CheckBoxListCell.forListView(_ -> new SimpleBooleanProperty(true)));
                    return listView;
                }),
                control("List view with controls in its cells", () -> {
                    ListView<String> listView = new ListView<>(items());
                    listView.setCellFactory(_ -> new ListCell<>() {
                        @Override
                        protected void updateItem(String item, boolean empty) {
                            super.updateItem(item, empty);
                            setGraphic(empty ? null : new HBox(new Label(item), new Hyperlink("Link"),
                                    new Button("Button"), new ToggleButton("Toggle"), new CheckBox("Check"),
                                    new RadioButton("Radio"), new MenuButton("Menu"), new SplitMenuButton(),
                                    new TextField("Text"), new ChoiceBox<>(items()), new ComboBox<>(items()),
                                    new Spinner<Integer>(0, 10, 5), new Slider(), new ProgressBar(0.5),
                                    new ProgressIndicator(0.5)));
                        }
                    });
                    return listView;
                }),
                control("Titled pane in a cell", () -> inACell(new TitledPane("Title", new Label("Label")))),
                control("Tab pane in a cell", () -> inACell(floatingTabPane())),
                control("Tool bar in a cell", () -> inACell(overflowToolBar())),
                control("Scroll bar in a cell", () -> inACell(new ScrollBar())),
                control("Chart in a cell", () -> inACell(
                        new PieChart(FXCollections.observableArrayList(new PieChart.Data("Data", 1))))),
                control("List view in a cell", () -> inACell(new ListView<>(items()))),
                control("Tree view in a cell", () -> inACell(new TreeView<>(treeRoot("Root", "Child")))),
                control("Table view in a cell", () -> inACell(table("Item"))),
                control("Tree table view in a cell", () -> inACell(treeTable("Root", "Child"))),
                control("Empty list view", ListView::new),
                control("Empty table view", TableView::new),
                control("Empty tree table view", TreeTableView::new),
                control("Check box table view", () -> checkBoxTable(false, items().toArray(String[]::new))),
                control("Check box table view with cell selection",
                        () -> checkBoxTable(true, items().toArray(String[]::new))),
                control("Table view with a label and a button outside its cells", DisabledTest::tableWithHeader),
                control("Tree view", () -> selectFirst(new TreeView<>(treeRoot("Root", "Child")))),
                control("Tree view with check boxes", () -> {
                    CheckBoxTreeItem<String> root = new CheckBoxTreeItem<>("Root");
                    root.getChildren().add(new CheckBoxTreeItem<>("Child"));
                    root.setExpanded(true);
                    TreeView<String> treeView = new TreeView<>(root);
                    treeView.setCellFactory(CheckBoxTreeCell.forTreeView());
                    return treeView;
                }),
                control("Tree table view", () -> checkBoxTreeTable(false, "Root", "Child")),
                control("Tree table view with cell selection", () -> checkBoxTreeTable(true, "Root", "Child")),
                control("Tab pane", () -> new TabPane(new Tab("Tab", new Label("Label")), new Tab("Other"))),
                control("Titled pane", () -> new TitledPane("Title", new Button("Button"))),
                control("Titled pane with a label as the graphic", () -> {
                    TitledPane titledPane = new TitledPane("Title", new Button("Button"));
                    titledPane.setGraphic(new Label("Graphic"));
                    return titledPane;
                }),
                control("Accordion", () -> new Accordion(new TitledPane("Title", new Label("Label")))),
                control("Pagination", () -> new Pagination(5)),
                control("Menu bar", () -> new MenuBar(new Menu("Menu"))),
                control("Tool bar", () -> new ToolBar(new Button("Button"))),
                control("Split pane", () -> new SplitPane(new Label("Left"), new Label("Right"))),
                control("Chart", () -> {
                    XYChart.Series<Number, Number> series = new XYChart.Series<>();
                    series.setName("Series");
                    series.getData().add(new XYChart.Data<>(1, 2));
                    LineChart<Number, Number> chart = new LineChart<>(new NumberAxis(), new NumberAxis());
                    chart.setTitle("Title");
                    chart.getData().add(series);
                    return chart;
                }));
    }

    private static ListView<Node> inACell(Node node) {
        return new ListView<>(FXCollections.observableArrayList(node));
    }

    /// As many items as it takes to show a scroll bar.
    private static ObservableList<String> items() {
        return FXCollections.observableArrayList(IntStream.range(0, 100).mapToObj(i -> "Item " + i).toList());
    }

    private static Supplier<Control> menuButton(Supplier<MenuItem> item) {
        return () -> {
            MenuItem disabled = item.get();
            disabled.setDisable(true);
            return new MenuButton("Menu", null, disabled);
        };
    }

    /// Whether the node is a part that draws something, like a text, mark, arrow or thumb. Not a frame around other
    /// parts, as containers like a menu bar keep theirs, also the line of a tab pane under its tabs.
    private static boolean paints(Node node) {
        return switch (node) {
            case Region region when region.getStyleClass().contains("tab-header-background") -> false;
            case Shape _ -> true;
            case Region region when region.getChildrenUnmodifiable().isEmpty() -> region.getBorder() != null
                    && !region.getBorder().isEmpty()
                    || region.getBackground() != null && region.getBackground().getFills().stream()
                    .anyMatch(fill -> !Color.TRANSPARENT.equals(fill.getFill()));
            default -> false;
        };
    }

    private static Stream<Arguments> popupControls() {
        return Stream.of(
                argumentSet("Menu item", menuButton(() -> new MenuItem("Item")), ".menu-item"),
                argumentSet("Check menu item", menuButton(() -> new CheckMenuItem("Check")), ".menu-item"),
                argumentSet("Menu", menuButton(() -> new Menu("Menu")), ".menu-item"),
                argumentSet("Date cell", (Supplier<Control>) () -> {
                    DatePicker datePicker = new DatePicker(DATE);
                    datePicker.setDayCellFactory(_ -> new DateCell() {
                        @Override
                        public void updateItem(LocalDate item, boolean empty) {
                            super.updateItem(item, empty);
                            setDisable(true);
                        }
                    });
                    return datePicker;
                }, ".day-cell"));
    }

    /// A label and a button in the table itself, like the header a library adds.
    private static TableView<String> tableWithHeader() {
        TableView<String> table = new TableView<>() {
            @Override
            protected Skin<?> createDefaultSkin() {
                HBox header = new HBox(new Label("Header"), new Button("Button"));
                return new TableViewSkin<>(this) {
                    {
                        getChildren().add(header);
                    }

                    @Override
                    protected void layoutChildren(double x, double y, double w, double h) {
                        super.layoutChildren(x, y, w, h);
                        header.autosize();
                    }
                };
            }
        };
        table.getColumns().add(new TableColumn<>("Column"));
        return table;
    }
}
