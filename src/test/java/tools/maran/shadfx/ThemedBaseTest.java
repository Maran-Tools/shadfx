package tools.maran.shadfx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToolBar;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.control.cell.CheckBoxTreeTableCell;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;

import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.Arguments.ArgumentSet;

/// Base class for the tests of the theme, with the scene, node and control helpers.
///
/// @author Marius Hanl
public abstract class ThemedBaseTest extends JavaFxTest {

    protected static final double EPS = 1e-6;
    protected static final double RADIUS = 8;
    protected static final double CHECK_BOX_RADIUS = 4;
    /// The contrasts of [DerivedColors], which the tests outside the package can not access.
    protected static final double HOVER_CONTRAST = DerivedColors.HOVER;
    protected static final double ARMED_CONTRAST = DerivedColors.ARMED;

    protected static final LocalDate DATE = LocalDate.of(2026, 1, 15);

    protected ThemedBaseTest() {
    }

    /// Applies the CSS and lays out twice, as skins create some parts like cells and page buttons during layout.
    protected static void applyCssAndLayout(Parent root) {
        root.applyCss();
        root.layout();
        root.applyCss();
        root.layout();
    }

    /// The link is underlined, hover and pressed fill it like a ghost button, the text and the underline stay.
    protected static void assertLinkStates(Colors colors, Hyperlink hyperlink) {
        assertTrue(hyperlink.isUnderline());
        state(hyperlink, "hover");
        assertEquals(colors.mutedHover(), fill(hyperlink));
        state(hyperlink, "armed");
        assertEquals(colors.mutedArmed(), fill(hyperlink));
        assertEquals(colors.primaryText(), hyperlink.getTextFill());
        assertTrue(hyperlink.isUnderline());
    }

    protected static CornerRadii backgroundRadii(Region region) {
        return region.getBackground().getFills().getFirst().getRadii();
    }

    protected static Paint border(Region region) {
        return region.getBorder().getStrokes().getFirst().getTopStroke();
    }

    protected static CornerRadii borderRadii(Region region) {
        return region.getBorder().getStrokes().getFirst().getRadii();
    }

    protected static TableView<String> cellSelectionTable() {
        TableView<String> table = table("Selected", "Other");
        table.getSelectionModel().setCellSelectionEnabled(true);
        table.getSelectionModel().select(0, table.getColumns().getFirst());
        return table;
    }

    protected static TreeTableView<String> cellSelectionTreeTable() {
        TreeTableView<String> treeTable = treeTable("Selected", "Other");
        treeTable.getSelectionModel().setCellSelectionEnabled(true);
        treeTable.getSelectionModel().select(0, treeTable.getColumns().getFirst());
        return treeTable;
    }

    /// A table of the items with a text column and a column of checked boxes. The first row is selected, or its check
    /// box with the cell selection.
    protected static TableView<String> checkBoxTable(boolean cellSelection, String... items) {
        TableView<String> table = table(items);
        TableColumn<String, Boolean> check = new TableColumn<>("Check");
        check.setCellValueFactory(_ -> new SimpleBooleanProperty(true));
        check.setCellFactory(CheckBoxTableCell.forTableColumn(check));
        table.getColumns().add(check);
        table.getSelectionModel().setCellSelectionEnabled(cellSelection);
        table.getSelectionModel().select(0, check);
        return table;
    }

    protected static TreeTableView<String> checkBoxTreeTable(boolean cellSelection, String root, String... children) {
        TreeTableView<String> treeTable = treeTable(root, children);
        TreeTableColumn<String, Boolean> check = new TreeTableColumn<>("Check");
        check.setCellValueFactory(_ -> new SimpleBooleanProperty(true));
        check.setCellFactory(CheckBoxTreeTableCell.forTreeTableColumn(check));
        treeTable.getColumns().add(check);
        treeTable.getSelectionModel().setCellSelectionEnabled(cellSelection);
        treeTable.getSelectionModel().select(0, check);
        return treeTable;
    }

    protected static void clearState(Node node, String pseudoClass) {
        node.pseudoClassStateChanged(PseudoClass.getPseudoClass(pseudoClass), false);
        node.applyCss();
    }

    protected static TitledPane collapsedTitledPane() {
        TitledPane titledPane = new TitledPane("Title", new Label("Content"));
        titledPane.setExpanded(false);
        return titledPane;
    }

    /// Returns the line between the columns, the right border of a table cell.
    protected static Paint columnLine(Region cell) {
        return cell.getBorder().getStrokes().getFirst().getRightStroke();
    }

    /// A radius of the rounded stylesheet in the default font, given in px at a 12px font.
    protected static double corner(double px) {
        return corner(Font.getDefault(), px);
    }

    protected static double corner(Font font, double px) {
        return scaled(font, px / 12);
    }

    protected static Button defaultButton() {
        Button button = new Button("Default");
        button.setDefaultButton(true);
        return button;
    }

    protected static ComboBox<String> editableComboBox() {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.setEditable(true);
        return comboBox;
    }

    /// The default font size, the radius of the round parts like a radio button or a thumb.
    protected static double em() {
        return Font.getDefault().getSize();
    }

    protected static Paint fill(Region region) {
        return region.getBackground().getFills().getFirst().getFill();
    }

    protected static List<Paint> fills(Region region) {
        return region.getBackground().getFills().stream().map(BackgroundFill::getFill).toList();
    }

    /// Like [#overflowTabPane()], with the style class of the floating tab pane.
    protected static TabPane floatingTabPane() {
        return styled(overflowTabPane(), TabPane.STYLE_CLASS_FLOATING);
    }

    protected static List<Insets> insets(Region region) {
        return region.getBackground().getFills().stream().map(BackgroundFill::getInsets).toList();
    }

    /// The theme with the class `inverse`, which sets the foreground as the background of its descendants.
    protected static List<String> inverse() {
        return Stream.concat(Theme.of(Palette.of()).stylesheets().stream(),
                Stream.of(Theme.dataUrl(".inverse { -fx-background: -foreground; }"))).toList();
    }

    /// The text of a cell, table rows hold it in their cells.
    protected static Labeled labeled(Region cell) {
        return cell instanceof Labeled labeled ? labeled
                : (Labeled) cell.getChildrenUnmodifiable().stream().filter(Labeled.class::isInstance).findFirst()
                        .orElseThrow();
    }

    /// Returns the first filled cell matching the selector other than the given one.
    protected static Region otherCell(Parent control, String selector, Region cell) {
        return (Region) control.lookupAll(selector + ":filled").stream().filter(other -> other != cell).findFirst()
                .orElseThrow();
    }

    protected static LocalDate otherDayThisMonth() {
        LocalDate today = LocalDate.now();
        return today.getDayOfMonth() == 1 ? today.plusDays(1) : today.minusDays(1);
    }

    /// A tab pane with as many tabs as it takes to show the overflow button, the last one disabled.
    protected static TabPane overflowTabPane() {
        TabPane tabPane = new TabPane();
        for (int i = 0; i < 10; i++) {
            tabPane.getTabs().add(new Tab("Tab " + i));
        }
        tabPane.getTabs().getLast().setDisable(true);
        tabPane.setMaxWidth(150);
        return tabPane;
    }

    /// A tool bar too narrow for its items, so the overflow button shows.
    protected static ToolBar overflowToolBar() {
        ToolBar toolBar = new ToolBar(new Button("One"), new Button("Two"), new Button("Three"));
        toolBar.setMaxWidth(100);
        return toolBar;
    }

    /// Returns the part of the control matching the selector, the control itself if there is no selector.
    protected static Region partOf(Region control, String selector) {
        return selector == null ? control : region(control, selector);
    }

    /// Returns the root of the first popup shown over the given stage, with the CSS applied.
    protected static Parent popupRoot(Stage owner) {
        Parent root = Window.getWindows().stream()
                .filter(window -> window instanceof PopupWindow popup && popup.getOwnerWindow() == owner)
                .map(window -> window.getScene().getRoot()).findFirst().orElseThrow();
        root.applyCss();
        return root;
    }

    /// A graphic filled with the looked-up color, to see the color a graphic like an icon gets.
    protected static Region probe(String color) {
        Region probe = new Region();
        probe.setStyle("-fx-background-color: " + color + ";");
        return probe;
    }

    protected static Insets quarterEm(Font font) {
        return new Insets(scaled(font, 0.25));
    }

    /// Returns the radius of the background, as all corners or the top left one have it.
    protected static double radius(Region region) {
        return backgroundRadii(region).getTopLeftHorizontalRadius();
    }

    /// Returns the first node matching the selector, which can contain pseudo-classes.
    protected static Region region(Node node, String selector) {
        return (Region) node.lookup(selector);
    }

    /// Puts the root into a scene with the rounded theme in the given color scheme and applies the CSS.
    protected static void render(ColorScheme scheme, Parent root) {
        render(scheme, root, Theme.of(Palette.of()).stylesheets());
    }

    protected static void render(ColorScheme scheme, Parent root, List<String> stylesheets) {
        Scene scene = new Scene(root, 400, 300);
        scene.getPreferences().setColorScheme(scheme);
        scene.getStylesheets().setAll(stylesheets);
        applyCssAndLayout(root);
    }

    /// The size in em of the font, rounded to a tenth.
    protected static double scaled(Font font, double size) {
        return Math.round(font.getSize() * size * 10) / 10.0;
    }

    protected static <T extends Control> T selectFirst(T view) {
        switch (view) {
            case ListView<?> list -> list.getSelectionModel().select(0);
            case TreeView<?> tree -> tree.getSelectionModel().select(0);
            case TableView<?> table -> table.getSelectionModel().select(0);
            case TreeTableView<?> treeTable -> treeTable.getSelectionModel().select(0);
            default -> throw new IllegalArgumentException(view.toString());
        }
        return view;
    }

    protected static ListView<String> selectedList(String... items) {
        return selectFirst(new ListView<>(FXCollections.observableArrayList(items)));
    }

    /// Shows the control on a stage, opens its popup and returns the popup's root.
    protected static Parent showPopup(ColorScheme scheme, Control control) {
        return showPopup(scheme, control, Theme.of(Palette.of()).stylesheets());
    }

    protected static Parent showPopup(ColorScheme scheme, Control control, List<String> stylesheets) {
        return showPopup(stage(scheme, stylesheets, control), control);
    }

    protected static Parent showPopup(Stage stage, Control control) {
        switch (control) {
            case ComboBoxBase<?> comboBox -> comboBox.show();
            case ChoiceBox<?> choiceBox -> choiceBox.show();
            case MenuButton menuButton -> menuButton.show();
            default -> throw new IllegalArgumentException(control.toString());
        }
        return popupRoot(stage);
    }

    /// Shows a stage with the content and the rounded theme in the given color scheme.
    protected static Stage stage(ColorScheme scheme, Node... content) {
        return stage(scheme, Theme.of(Palette.of()).stylesheets(), content);
    }

    protected static Stage stage(ColorScheme scheme, List<String> stylesheets, Node... content) {
        Stage stage = new Stage();
        stage.setScene(new Scene(new StackPane(content)));
        stage.getScene().getPreferences().setColorScheme(scheme);
        stage.getScene().getStylesheets().setAll(stylesheets);
        stage.show();
        applyCssAndLayout(stage.getScene().getRoot());
        return stage;
    }

    protected static void state(Node node, String... pseudoClasses) {
        for (String pseudoClass : pseudoClasses) {
            node.pseudoClassStateChanged(PseudoClass.getPseudoClass(pseudoClass), true);
        }
        node.applyCss();
    }

    protected static <T extends Node> T styled(T node, String... styleClasses) {
        node.getStyleClass().addAll(styleClasses);
        return node;
    }

    protected static TableView<String> table(String... items) {
        TableColumn<String, String> column = new TableColumn<>("Column");
        column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
        TableView<String> table = new TableView<>(FXCollections.observableArrayList(items));
        table.getColumns().add(column);
        return table;
    }

    protected static Paint textFill(Node node, String selector) {
        return ((Labeled) node.lookup(selector)).getTextFill();
    }

    protected static TreeItem<String> treeRoot(String root, String... children) {
        TreeItem<String> item = new TreeItem<>(root);
        for (String child : children) {
            item.getChildren().add(new TreeItem<>(child));
        }
        item.setExpanded(true);
        return item;
    }

    protected static TreeTableView<String> treeTable(String root, String... children) {
        TreeTableColumn<String, String> column = new TreeTableColumn<>("Column");
        column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getValue()));
        TreeTableView<String> treeTable = new TreeTableView<>(treeRoot(root, children));
        treeTable.getColumns().add(column);
        return treeTable;
    }

    /// Each argument set once per color scheme, which is added last.
    protected static Stream<Arguments> withSchemes(Stream<? extends Arguments> sets) {
        return sets.flatMap(set -> Stream.of(ColorScheme.values()).map(scheme -> {
            Object[] arguments = Arrays.copyOf(set.get(), set.get().length + 1);
            arguments[arguments.length - 1] = scheme;
            return argumentSet(((ArgumentSet) set).getName() + " " + scheme, arguments);
        }));
    }
}
