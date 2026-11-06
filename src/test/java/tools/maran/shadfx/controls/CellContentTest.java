package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.ChoiceBoxListCell;
import javafx.scene.control.cell.ChoiceBoxTableCell;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests of links, color classes and controls in the cells of the list, tree, table and tree table views.
///
/// @author Marius Hanl
class CellContentTest extends ThemedBaseTest {

    @DisplayName("Filled and ghost buttons stay visible on the focused selected cell of every view")
    @ParameterizedTest
    @MethodSource("viewsWithGraphic")
    void testButtonsInAFocusedSelectedCell(Function<Node, Control> viewWithGraphic) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(ColorScheme.LIGHT);
            List<Control> filled = Stream.of(Styles.PRIMARY, Styles.DESTRUCTIVE)
                    .flatMap(styleClass -> Stream.<Control>of(styled(new Button("Button"), styleClass),
                            styled(new MenuButton("Menu"), styleClass),
                            styled(new SplitMenuButton(), styleClass)))
                    .toList();
            List<Control> ghosts = Stream.<Control>of(new Button("Button"), new MenuButton("Menu"),
                    new SplitMenuButton(), new ToggleButton("Toggle"))
                    .map(ghost -> styled(ghost, Styles.GHOST))
                    .toList();
            HBox graphic = new HBox();
            graphic.getChildren().addAll(filled);
            graphic.getChildren().addAll(ghosts);
            Control view = viewWithGraphic.apply(graphic);
            render(ColorScheme.LIGHT, new StackPane(view));
            state(view, "focused");

            for (Region part : buttonParts(filled)) {
                assertEquals(colors.primaryForeground(), border(part), part::toString);
            }
            for (Region part : buttonParts(ghosts)) {
                state(part, "hover");
                assertEquals(colors.primaryHover(), fill(part), part::toString);
            }
        });
    }

    @DisplayName("A choice box is readable in a focused selected cell")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testChoiceBoxIsReadableInAFocusedSelectedCell(ColorScheme scheme) {
        runOnFxThread(() -> {
            ListView<String> listView = new ListView<>(FXCollections.observableArrayList("Item"));
            listView.setEditable(true);
            listView.setCellFactory(ChoiceBoxListCell.forListView("Item"));
            stage(scheme, listView);
            listView.requestFocus();
            listView.getSelectionModel().select(0);
            listView.edit(0);
            listView.applyCss();
            Region choiceBox = region(listView, ".list-cell:selected > .choice-box");

            assertEquals(Colors.of(scheme).primary(), fills(region(listView, ".list-cell:selected")).getLast());
            assertReadable(textFill(choiceBox, ".label"), fill(choiceBox));
        });
    }

    /// With a colored primary, on which the neutral colors of these controls are not visible.
    @DisplayName("Primary, ghost and range controls stay visible on a focused selected cell")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testControlsAreVisibleInAFocusedSelectedCell(ColorScheme scheme) {
        runOnFxThread(() -> {
            Button defaultButton = defaultButton();
            Button primary = styled(new Button("Primary"), Styles.PRIMARY);
            Button destructive = styled(new Button("Destructive"), Styles.DESTRUCTIVE);
            MenuButton primaryMenu = styled(new MenuButton("Primary"), Styles.PRIMARY);
            SplitMenuButton primarySplit = styled(new SplitMenuButton(), Styles.PRIMARY);
            VBox ghostClasses = new VBox();
            Stream.of(Styles.PRIMARY, Styles.MUTED, Styles.DESTRUCTIVE)
                    .forEach(styleClass -> ghostClasses.getChildren().add(styled(new Label(styleClass), styleClass)));
            Button ghost = styled(new Button("Ghost", ghostClasses), Styles.GHOST);
            MenuButton ghostMenu = styled(new MenuButton("Ghost"), Styles.GHOST);
            SplitMenuButton ghostSplit = styled(new SplitMenuButton(), Styles.GHOST);
            ghostSplit.setText("Ghost");
            ToggleButton ghostToggle = styled(new ToggleButton("Ghost"), Styles.GHOST);
            ToggleButton toggleButton = new ToggleButton("Toggle");
            toggleButton.setSelected(true);
            Slider slider = new Slider();
            ProgressIndicator progressIndicator = new ProgressIndicator();
            ProgressIndicator determinate = new ProgressIndicator(0.6);
            Label icon = styled(new Label("Icon"), Styles.MUTED);
            Button outline = new Button("Outline", icon);
            Label cardLabel = new Label("Card");
            Hyperlink cardLink = new Hyperlink("Link");
            TextField cardTextField = new TextField("Text");
            CheckBox cardCheckBox = new CheckBox("Check");
            CheckBox cardChecked = new CheckBox("Checked");
            cardChecked.setSelected(true);
            Slider cardSlider = new Slider();
            VBox card = styled(new VBox(cardLabel, cardLink, cardTextField, cardCheckBox, cardChecked, cardSlider),
                    Styles.CARD);
            Label comboIcon = styled(new Label("Icon"), Styles.MUTED);
            Label comboLabel = new Label("Label");
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
            comboBox.setValue("Item");
            comboBox.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(new HBox(comboIcon, comboLabel));
                }
            });
            ListView<Node> view = selectFirst(new ListView<>(FXCollections.observableArrayList(
                    new HBox(defaultButton, primary, destructive, primaryMenu, primarySplit, ghost, ghostMenu,
                            ghostSplit, ghostToggle, toggleButton, slider, progressIndicator, determinate, outline,
                            comboBox, card))));
            render(scheme, new StackPane(view), Theme.of(Palette.of(Color.ROYALBLUE)).stylesheets());
            state(view, "focused");
            Paint cell = fills(region(view, ".list-cell:selected")).getLast();

            for (Region button : List.of(defaultButton, primary, destructive, primaryMenu,
                    region(primarySplit, ".label"), region(primarySplit, ".arrow-button"), toggleButton)) {
                assertVisible(border(button), cell);
            }
            assertSelectionText(ghostClasses, ghost.getTextFill());
            for (Labeled button : List.of(ghost, ghostMenu, ghostToggle, (Labeled) region(ghostSplit, ".label"))) {
                assertReadable(button.getTextFill(), cell);
                state(button, "hover");
                assertReadable(button.getTextFill(), fill(button));
                state(button, "armed");
                assertReadable(button.getTextFill(), fill(button));
            }
            assertVisible(fills(region(slider, ".thumb")).get(1), cell);
            assertVisible(fill(region(slider, ".track")), cell);
            assertVisible(fill(region(progressIndicator, ".segment")), cell);
            // A color class on a control with its own fill keeps its color
            assertEquals(Colors.of(scheme).mutedForeground(), icon.getTextFill());
            assertEquals(Colors.of(scheme).mutedForeground(), comboIcon.getTextFill());
            assertEquals(Colors.of(scheme).foreground(), comboLabel.getTextFill());
            assertEquals(Colors.of(scheme).foreground(), cardLabel.getTextFill());
            assertReadable(cardLink.getTextFill(), fill(card));
            state(cardLink, "hover");
            assertReadable(cardLink.getTextFill(), fill(cardLink));
            state(cardLink, "armed");
            assertReadable(cardLink.getTextFill(), fill(cardLink));
            assertVisible(border(cardTextField), fill(card));
            assertVisible(border(region(cardCheckBox, ".box")), fill(card));
            assertVisible(fill(region(cardChecked, ".box")), border(region(cardChecked, ".box")), fill(card));
            assertVisible(fill(region(cardSlider, ".track")), fill(card));
            Region progress = region(determinate, ".progress");
            assertVisible(fills(progress).getLast(), fill(progress), fills(region(determinate, ".indicator")).getLast());
        });
    }

    /// With a primary of just 3:1 on the background, which needs its edge on the fill of the selection.
    @DisplayName("Controls stay visible on a selected cell without focus, also pressed or with the ring")
    @ParameterizedTest
    @CsvSource({ "LIGHT, false", "DARK, false", "LIGHT, true", "DARK, true" })
    void testControlsAreVisibleInASelectedCellWithoutFocus(ColorScheme scheme, boolean cellSelection) {
        runOnFxThread(() -> {
            CheckBox checkBox = new CheckBox("Check");
            TextField textField = new TextField("Text");
            CheckBox checked = new CheckBox("Checked");
            checked.setSelected(true);
            Slider slider = new Slider();
            ProgressIndicator progressIndicator = new ProgressIndicator();
            Hyperlink link = new Hyperlink("Link");
            Button ghost = styled(new Button("Ghost"), Styles.GHOST);
            TableColumn<Node, Node> column = new TableColumn<>("Column");
            column.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
            TableView<Node> view = new TableView<>(FXCollections.observableArrayList(
                    new HBox(checkBox, textField, checked, slider, progressIndicator, link, ghost)));
            view.getColumns().add(column);
            view.getSelectionModel().setCellSelectionEnabled(cellSelection);
            view.getSelectionModel().select(0, column);
            render(scheme, new StackPane(view), Theme.of(Palette.of(Color.ROYALBLUE)).stylesheets());
            Region row = region(view, cellSelection ? ".table-cell:selected" : ".table-row-cell:selected");
            Paint cell = fills(row).getLast();

            for (Region input : List.of(region(checkBox, ".box"), textField, region(checked, ".box"))) {
                assertVisible(border(input), cell);
            }
            assertVisible(fill(region(slider, ".track")), cell);
            assertVisible(fills(region(slider, ".thumb")).get(1), cell);
            assertVisible(fill(region(progressIndicator, ".segment")), cell);
            for (Labeled button : List.of(link, ghost)) {
                state(button, "hover");
                assertNotEquals(cell, fill(button));
                state(button, "armed");
                assertNotEquals(cell, fill(button));
                assertReadable(button.getTextFill(), fill(button));
            }
            state(textField, "focused");
            assertVisible(border(textField), cell);
        });
    }

    /// With a light primary, on which neither the input border nor the fill of these controls is visible.
    @DisplayName("Text fields and unchecked check boxes and radio buttons stay visible on a light primary cell")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testInputsAreVisibleInAFocusedSelectedCell(ColorScheme scheme) {
        runOnFxThread(() -> {
            CheckBox checkBox = new CheckBox("Check");
            RadioButton radioButton = new RadioButton("Radio");
            TextField textField = new TextField("Text");
            ListView<Node> view = selectFirst(new ListView<>(FXCollections.observableArrayList(
                    new HBox(checkBox, radioButton, textField))));
            render(scheme, new StackPane(view), Theme.of(Palette.of(Color.web("#ffd700"))).stylesheets());
            state(view, "focused");
            Paint cell = fills(region(view, ".list-cell:selected")).getLast();

            for (Region input : List.of(region(checkBox, ".box"), region(radioButton, ".radio"), textField)) {
                assertVisible(border(input), cell);
            }
        });
    }

    @DisplayName("A link and the color classes have the text color of a focused selected cell")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testLinkAndColorClassesInAFocusedSelectedCell(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            VBox graphic = linkAndColorClasses();
            Hyperlink link = (Hyperlink) graphic.getChildren().getFirst();
            Text text = (Text) graphic.getChildren().get(1);
            ListView<Node> listView = selectFirst(new ListView<>(FXCollections.observableArrayList(graphic)));
            render(scheme, listView);

            // Without focus the selection is muted, on which their own colors are readable
            Paint muted = fills(region(listView, ".list-cell:selected")).getLast();
            assertEquals(colors.primaryText(), link.getTextFill());
            assertEquals(colors.mutedForeground(), text.getFill());
            for (Node label : graphic.lookupAll(".label")) {
                assertReadable(((Label) label).getTextFill(), muted);
            }

            state(listView, "focused");
            assertSelectionText(graphic, colors.primaryForeground());
            // The states of a ghost button on the primary
            state(link, "hover");
            assertEquals(colors.primaryHover(), fill(link));
            assertReadable(link.getTextFill(), fill(link));
        });
    }

    @DisplayName("A link and the color classes have the text color of a focused selected tree or table row or cell")
    @ParameterizedTest
    @CsvSource({ "LIGHT, false", "DARK, false", "LIGHT, true", "DARK, true" })
    void testLinkAndColorClassesInAFocusedSelectedTreeOrTableRowOrCell(ColorScheme scheme, boolean cellSelection) {
        runOnFxThread(() -> {
            VBox inTree = linkAndColorClasses();
            VBox inTable = linkAndColorClasses();
            VBox inTreeTable = linkAndColorClasses();
            TreeView<Node> treeView = selectFirst(new TreeView<>(new TreeItem<>(inTree)));
            TableColumn<Node, Node> column = new TableColumn<>("Column");
            column.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
            TableView<Node> tableView = new TableView<>(FXCollections.observableArrayList(inTable));
            tableView.getColumns().add(column);
            TreeTableColumn<Node, Node> treeColumn = new TreeTableColumn<>("Column");
            treeColumn.setCellValueFactory(data -> data.getValue().valueProperty());
            TreeTableView<Node> treeTableView = new TreeTableView<>(new TreeItem<>(inTreeTable));
            treeTableView.getColumns().add(treeColumn);
            tableView.getSelectionModel().setCellSelectionEnabled(cellSelection);
            tableView.getSelectionModel().select(0, column);
            treeTableView.getSelectionModel().setCellSelectionEnabled(cellSelection);
            treeTableView.getSelectionModel().select(0, treeColumn);
            render(scheme, new HBox(treeView, tableView, treeTableView));

            Colors colors = Colors.of(scheme);
            for (Control view : List.of(treeView, tableView, treeTableView)) {
                state(view, "focused");
            }
            for (VBox graphic : List.of(inTree, inTable, inTreeTable)) {
                assertSelectionText(graphic, colors.primaryForeground());
                Hyperlink link = (Hyperlink) graphic.getChildren().getFirst();
                state(link, "hover");
                assertEquals(colors.primaryHover(), fill(link));
            }
        });
    }

    @DisplayName("A link and the color classes have the text color of the selected cell of a combo box popup")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testLinkAndColorClassesInASelectedComboBoxPopupCell(ColorScheme scheme) {
        runOnFxThread(() -> {
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
            comboBox.setCellFactory(_ -> new ListCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : linkAndColorClasses());
                }
            });
            comboBox.getSelectionModel().select(0);
            Parent popup = showPopup(scheme, comboBox);

            ListCell<?> selected = (ListCell<?>) popup.lookup(".list-cell:selected");
            assertSelectionText((VBox) selected.getGraphic(), Colors.of(scheme).primaryForeground());
        });
    }

    @DisplayName("The states of a link and a ghost button are visible on the fill of the keyboard focus")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testLinkAndGhostStatesAreVisibleWithTheKeyboardFocus(ColorScheme scheme) {
        runOnFxThread(() -> {
            Hyperlink link = new Hyperlink("Link");
            Button ghost = styled(new Button("Ghost"), Styles.GHOST);
            ListView<Node> view = selectFirst(new ListView<>(FXCollections.observableArrayList(new HBox(link, ghost))));
            render(scheme, new StackPane(view), Theme.of(Palette.of(Color.ROYALBLUE)).stylesheets());
            state(view, "focused", "focus-visible");
            Region cell = region(view, ".list-cell:selected");
            state(cell, "focused");
            Paint cellFill = fills(cell).getLast();

            for (Labeled button : List.of(link, ghost)) {
                state(button, "hover");
                Paint hover = fill(button);
                assertNotEquals(cellFill, hover);
                assertReadable(button.getTextFill(), hover);
                state(button, "armed");
                assertNotEquals(cellFill, fill(button));
                assertNotEquals(hover, fill(button));
            }
        });
    }

    @DisplayName("The popup of a control in a selected cell has readable text, not the text of the cell")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testPopupOfAControlInASelectedCellIsReadable(ColorScheme scheme) {
        runOnFxThread(() -> {
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
            TextField textField = new TextField();
            Hyperlink link = new Hyperlink("Link");
            ContextMenu contextMenu = new ContextMenu(new CustomMenuItem(new CheckBox("Item")),
                    new CustomMenuItem(link));
            ListView<Control> listView = new ListView<>(FXCollections.observableArrayList(comboBox, textField));
            listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
            listView.getSelectionModel().selectAll();
            Stage stage = stage(scheme, listView);

            comboBox.show();
            state(listView, "focused");
            Parent popup = popupRoot(stage);
            assertReadable(textFill(popup, ".list-cell"), fill(region(popup, ".list-view")));

            comboBox.hide();
            contextMenu.show(textField, Side.BOTTOM, 0, 0);
            popup = popupRoot(stage);
            assertReadable(textFill(popup, ".check-box"),
                    fill(region(popup, ".context-menu > .context-menu")));
            assertReadable(link.getTextFill(), fill(region(popup, ".context-menu > .context-menu")));
            assertVisible(border(region(popup, ".box")), fill(region(popup, ".context-menu > .context-menu")));

            // The menu of the cell itself has the background color, not the selection of its owner
            contextMenu.hide();
            contextMenu.show(listView.lookup(".list-cell:selected"), Side.BOTTOM, 0, 0);
            assertEquals(Colors.of(scheme).background(),
                    fill(region(popupRoot(stage), ".context-menu > .context-menu")));
        });
    }

    @DisplayName("The text field of an editing cell fits a cell of 2em and is square")
    @Test
    void testTextFieldFitsAnEditingCellOfTwoEm() {
        runOnFxThread(() -> {
            TableColumn<String, String> column = new TableColumn<>();
            column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
            column.setCellFactory(TextFieldTableCell.forTableColumn());
            TableView<String> table = new TableView<>(FXCollections.observableArrayList("Item"));
            table.setEditable(true);
            table.setFixedCellSize(2 * Font.getDefault().getSize());
            table.getColumns().add(column);
            stage(ColorScheme.LIGHT, table);
            table.requestFocus();
            table.edit(0, column);
            applyCssAndLayout(table);
            Region textField = region(table, ".table-cell > .text-field");
            Region cell = (Region) textField.getParent();

            assertTrue(textField.getHeight() <= cell.getHeight() - cell.snappedTopInset() - cell.snappedBottomInset());
            assertEquals(CornerRadii.EMPTY, textField.getBackground().getFills().getFirst().getRadii());
        });
    }

    @DisplayName("The arrow of the combo box of an editing cell is at its text, also with a fixed cell size of all lists")
    @Test
    void testComboBoxArrowOfAnEditingCellIsAtItsText() {
        runOnFxThread(() -> {
            TableColumn<String, String> column = new TableColumn<>();
            column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
            column.setCellFactory(ComboBoxTableCell.forTableColumn("Item"));
            TableView<String> table = new TableView<>(FXCollections.observableArrayList("Item"));
            table.setEditable(true);
            table.getColumns().add(column);
            // Also sets it on the list of the combo box, which makes its button cell higher than the row content
            String fixedCellSize = "data:text/css;base64," + Base64.getEncoder().encodeToString(
                    ".list-view, .table-view { -fx-fixed-cell-size: 2em; }".getBytes(StandardCharsets.UTF_8));
            stage(ColorScheme.LIGHT, Stream.concat(Theme.of(Palette.of()).stylesheets().stream(),
                    Stream.of(fixedCellSize)).toList(), table);
            table.requestFocus();
            table.edit(0, column);
            applyCssAndLayout(table);
            Region comboBox = region(table, ".table-cell > .combo-box");
            Node text = labeled(comboBox).lookup(".text");
            Node arrow = comboBox.lookup(".arrow");

            assertEquals(text.localToScene(text.getLayoutBounds()).getCenterY(),
                    arrow.localToScene(arrow.getLayoutBounds()).getCenterY(), 1);
        });
    }

    @DisplayName("The arrow of the combo box and choice box of an editing cell is as far from the frame as outside")
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void testArrowOfAnEditingCellIsAsFarFromTheFrameAsOutside(boolean choiceBox) {
        runOnFxThread(() -> {
            TableColumn<String, String> column = new TableColumn<>();
            column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
            column.setCellFactory(choiceBox ? ChoiceBoxTableCell.forTableColumn("Item")
                    : ComboBoxTableCell.forTableColumn("Item"));
            TableView<String> table = new TableView<>(FXCollections.observableArrayList("Item"));
            table.setEditable(true);
            table.getColumns().add(column);
            Region outside = choiceBox ? new ChoiceBox<>(FXCollections.observableArrayList("Item"))
                    : new ComboBox<>(FXCollections.observableArrayList("Item"));
            stage(ColorScheme.LIGHT, new VBox(table, outside));
            table.edit(0, column);
            applyCssAndLayout(table);
            Region editor = region(table, choiceBox ? ".table-cell > .choice-box" : ".table-cell > .combo-box");

            assertEquals(arrowToFrame(outside), arrowToFrame(editor), 1);
        });
    }

    @DisplayName("The text field of an editing cell frames the cell and keeps its text in place")
    @Test
    void testTextFieldFramesAnEditingCell() {
        runOnFxThread(() -> {
            TableColumn<String, String> column = new TableColumn<>();
            column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
            column.setCellFactory(TextFieldTableCell.forTableColumn());
            TableView<String> table = new TableView<>(FXCollections.observableArrayList("Item"));
            table.setEditable(true);
            table.getColumns().add(column);
            stage(ColorScheme.LIGHT, table);
            Node text = table.lookup(".table-cell:filled > .text");
            Bounds textBounds = text.localToScene(text.getBoundsInLocal());
            table.requestFocus();
            table.edit(0, column);
            applyCssAndLayout(table);
            Region textField = region(table, ".table-cell > .text-field");
            Region cell = (Region) textField.getParent();
            Bounds frame = textField.localToScene(textField.getLayoutBounds());
            Insets insets = textField.getBorder().getStrokes().getFirst().getInsets();
            Bounds cellBounds = cell.localToScene(cell.getLayoutBounds());

            assertEquals(cellBounds.getMinX(), frame.getMinX() + insets.getLeft(), 1);
            assertEquals(cellBounds.getMaxX(), frame.getMaxX() - insets.getRight(), 1);
            Node editingText = textField.lookup(".text");
            assertEquals(textBounds, editingText.localToScene(editingText.getBoundsInLocal()));
        });
    }

    @DisplayName("A selected cell with :editing draws the frame, its text field is transparent and keeps its text in place")
    @Test
    void testEditingCellDrawsTheFrame() {
        runOnFxThread(() -> {
            TableColumn<String, String> column = new TableColumn<>();
            column.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
            column.setCellFactory(TextFieldTableCell.forTableColumn());
            TableView<String> table = new TableView<>(FXCollections.observableArrayList("Item"));
            table.setEditable(true);
            table.getColumns().add(column);
            table.getSelectionModel().select(0);
            stage(ColorScheme.LIGHT, table);
            table.edit(0, column);
            applyCssAndLayout(table);
            Region textField = region(table, ".table-cell > .text-field");
            Region cell = (Region) textField.getParent();
            double textX = textField.lookup(".text").localToScene(0, 0).getX();
            state(cell, "editing");

            assertEquals(List.of(Colors.LIGHT.mutedForeground(), Colors.LIGHT.outlineFill()), fills(cell));
            assertNull(textField.getBackground());
            assertEquals(Color.TRANSPARENT, textField.getBorder().getStrokes().getFirst().getTopStroke());
            assertEquals(textX, textField.lookup(".text").localToScene(0, 0).getX());
        });
    }

    /// The distance of the arrow from the right of the frame.
    private static double arrowToFrame(Region control) {
        Node arrow = control.lookup(".arrow");
        double frame = control.getWidth() - control.getBorder().getStrokes().getFirst().getInsets().getRight();
        return control.localToScene(frame, 0).getX() - arrow.localToScene(arrow.getLayoutBounds()).getMaxX();
    }

    private static void assertSelectionText(VBox graphic, Paint text) {
        for (Node child : graphic.getChildren()) {
            assertEquals(text, child instanceof Text t ? t.getFill() : ((Labeled) child).getTextFill(),
                    child::toString);
        }
    }

    /// The buttons, of a split menu button its label and arrow button.
    private static List<Region> buttonParts(List<Control> buttons) {
        return buttons.stream()
                .flatMap(button -> button instanceof SplitMenuButton
                        ? Stream.of(region(button, ".label"), region(button, ".arrow-button"))
                        : Stream.of(button))
                .toList();
    }

    /// A link, a muted text and a label per color class.
    private static VBox linkAndColorClasses() {
        VBox graphic = new VBox(new Hyperlink("Link"), styled(new Text("Text"), Styles.MUTED));
        Stream.of(Styles.PRIMARY, Styles.MUTED, Styles.DESTRUCTIVE)
                .forEach(styleClass -> graphic.getChildren().add(styled(new Label(styleClass), styleClass)));
        return graphic;
    }

    private static Control tableWithGraphic(Node graphic, boolean cellSelection) {
        TableColumn<Node, Node> column = new TableColumn<>("Column");
        column.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue()));
        TableView<Node> table = new TableView<>(FXCollections.observableArrayList(graphic));
        table.getColumns().add(column);
        table.getSelectionModel().setCellSelectionEnabled(cellSelection);
        table.getSelectionModel().select(0, column);
        return table;
    }

    private static Control treeTableWithGraphic(Node graphic, boolean cellSelection) {
        TreeTableColumn<Node, Node> column = new TreeTableColumn<>("Column");
        column.setCellValueFactory(data -> data.getValue().valueProperty());
        TreeTableView<Node> treeTable = new TreeTableView<>(new TreeItem<>(graphic));
        treeTable.getColumns().add(column);
        treeTable.getSelectionModel().setCellSelectionEnabled(cellSelection);
        treeTable.getSelectionModel().select(0, column);
        return treeTable;
    }

    private static Arguments viewWithGraphic(String name, Function<Node, Control> view) {
        return argumentSet(name, view);
    }

    /// The views with the graphic in the first, selected cell.
    private static Stream<Arguments> viewsWithGraphic() {
        return Stream.of(
                viewWithGraphic("List view", graphic ->
                        selectFirst(new ListView<>(FXCollections.observableArrayList(graphic)))),
                viewWithGraphic("Tree view", graphic -> selectFirst(new TreeView<>(new TreeItem<>(graphic)))),
                viewWithGraphic("Table view", graphic -> tableWithGraphic(graphic, false)),
                viewWithGraphic("Table view with cell selection", graphic -> tableWithGraphic(graphic, true)),
                viewWithGraphic("Tree table view", graphic -> treeTableWithGraphic(graphic, false)),
                viewWithGraphic("Tree table view with cell selection", graphic -> treeTableWithGraphic(graphic, true)));
    }
}
