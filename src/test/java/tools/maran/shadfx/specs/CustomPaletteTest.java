package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Pagination;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests of the controls with a custom palette: any primary, background and foreground keep the text readable
/// and the graphics visible.
///
/// @author Marius Hanl
class CustomPaletteTest extends ThemedBaseTest {

    /// A mid-tone primary, on which the brightness ladder of Modena would pick the text with too little contrast.
    @DisplayName("A label as the graphic of a button is readable for any primary")
    @Test
    void testButtonGraphicIsReadableForAnyPrimary() {
        runOnFxThread(() -> {
            Label graphic = new Label("Graphic");
            Button button = new Button("Button", graphic);
            render(ColorScheme.LIGHT, new StackPane(button),
                    Theme.of(Palette.of(Color.web("#409c11"))).stylesheets());

            assertEquals(button.getTextFill(), graphic.getTextFill());
            assertReadable(graphic.getTextFill(), fill(button));
        });
    }

    @DisplayName("The header of a dragged column is readable for any primary")
    @ParameterizedTest
    @ValueSource(strings = { "#171717", "#ffd700" })
    void testColumnDragHeaderIsReadableForAnyPrimary(String primary) {
        runOnFxThread(() -> {
            TableView<String> tableView = table();
            render(ColorScheme.LIGHT, tableView, Theme.of(Palette.of(Color.web(primary))).stylesheets());

            Region header = region(tableView, ".column-drag-header");
            assertEquals(Color.web(primary), fill(header));
            assertReadable(textFill(header, ".label"), fill(header));
        });
    }

    /// A mid-tone primary, on which the brightness ladder of Modena would pick the text with too little contrast,
    /// and a bright one, which only the edge makes visible on the background.
    @DisplayName("A focused selected cell has readable text and is visible for any primary")
    @ParameterizedTest
    @MethodSource("selectableControls")
    void testFocusedSelectedCellIsReadableAndVisibleForAnyPrimary(Supplier<Control> control, String selector) {
        runOnFxThread(() -> {
            for (Color primary : List.of(Color.web("#409c11"), Color.web("#ffd700"))) {
                Control view = control.get();
                render(ColorScheme.LIGHT, view, Theme.of(Palette.of(primary)).stylesheets());
                state(view, "focused");

                Region cell = region(view, selector + ":selected");
                assertEquals(primary, fills(cell).getLast());
                assertReadable(labeled(cell).getTextFill(), fills(cell).getLast());
                assertVisible(fills(cell).getLast(), fills(cell).get(fills(cell).size() - 2), Color.WHITE);
            }
        });
    }

    @DisplayName("Focused menus, selected popup cells and week numbers are visible for any primary")
    @ParameterizedTest
    @CsvSource({ "LIGHT, #ffd700", "DARK, #1a1a1a" })
    void testMenusAndPopupsAreVisibleForAnyPrimary(ColorScheme scheme, String primary) {
        runOnFxThread(() -> {
            MenuBar menuBar = new MenuBar(new Menu("File"));
            ComboBox<String> comboBox = new ComboBox<>(FXCollections.observableArrayList("Item"));
            comboBox.getSelectionModel().select(0);
            DatePicker datePicker = new DatePicker(DATE);
            datePicker.setShowWeekNumbers(true);
            ContextMenu contextMenu = new ContextMenu(new MenuItem("Item"));
            Stage stage = stage(scheme, Theme.of(Palette.of(Color.web(primary))).stylesheets(),
                    new HBox(menuBar, comboBox, datePicker));
            Paint background = fill((Region) stage.getScene().getRoot());

            Region menu = region(menuBar, ".menu-button");
            state(menu, "focused");
            assertVisible(fill(menu), background);

            contextMenu.show(stage);
            Region item = region(popupRoot(stage), ".menu-item");
            state(item, "focused");
            assertVisible(fill(item), background);
            contextMenu.hide();

            comboBox.show();
            Region cell = region(popupRoot(stage), ".list-cell:selected");
            assertVisible(fill(cell), background);
            comboBox.hide();

            datePicker.show();
            Parent popup = popupRoot(stage);
            assertVisible(fill(region(popup, ".selected")), background);
            assertReadable(textFill(popup, ".week-number-cell"), background);
        });
    }

    @DisplayName("The palette follows a color scheme switch")
    @Test
    void testPaletteFollowsTheColorSchemeSwitch() {
        runOnFxThread(() -> {
            Color light = Color.rgb(65, 105, 225);
            Color dark = Color.rgb(135, 206, 250);
            Button button = defaultButton();
            StackPane root = new StackPane(button);
            render(ColorScheme.LIGHT, root, Theme.of(Palette.of().withPrimary(light, dark)).stylesheets());
            assertEquals(light, fill(button));

            root.getScene().getPreferences().setColorScheme(ColorScheme.DARK);
            root.applyCss();

            assertEquals(dark, fill(button));
            assertEquals(Colors.DARK.background(), fill(root));
        });
    }

    /// Only the delegation, as the preferences need the toolkit. PaletteTest covers the palette of the preferences.
    @DisplayName("A palette of the platform preferences has their colors in their color scheme")
    @Test
    void testPaletteOfThePlatformPreferences() {
        runOnFxThread(() -> {
            Platform.Preferences preferences = Platform.getPreferences();
            Palette palette = Palette.of(preferences);

            assertEquals(List.of(preferences.getAccentColor(), preferences.getBackgroundColor(),
                            preferences.getForegroundColor()),
                    preferences.getColorScheme() == ColorScheme.DARK
                            ? List.of(palette.darkPrimary(), palette.darkBackground(), palette.darkForeground())
                            : List.of(palette.lightPrimary(), palette.lightBackground(), palette.lightForeground()));
        });
    }

    /// The colors of the other scheme differ, a background that is dark in the light scheme, and a mid-tone one.
    @DisplayName("The palette sets the background and the text is its foreground on any background")
    @ParameterizedTest
    @CsvSource({ "LIGHT, #ffffff, #000000", "DARK, #101418, #f0f0f0", "LIGHT, #101418, #f0f0f0",
            "DARK, #606060, #ffffff" })
    void testPaletteSetsBackgroundAndForeground(ColorScheme scheme, String background, String foreground) {
        runOnFxThread(() -> {
            Color bg = Color.web(background);
            Color fg = Color.web(foreground);
            Label label = new Label("Label");
            Text text = new Text("Text");
            ListView<String> listView = selectedList("Selected");
            VBox root = new VBox(label, text, listView);
            Palette palette = scheme == ColorScheme.LIGHT
                    ? Palette.of(Color.ROYALBLUE).withBackground(bg, Color.BLACK).withForeground(fg, Color.WHITE)
                    : Palette.of(Color.ROYALBLUE).withBackground(Color.WHITE, bg).withForeground(Color.BLACK, fg);
            render(scheme, root, Theme.of(palette).stylesheets());

            assertEquals(bg, fill(root));
            assertEquals(fg, label.getTextFill());
            assertEquals(fg, text.getFill());
            assertEquals(fg, textFill(listView, ".list-cell:selected"));
        });
    }

    /// The default palette has the same color for both, so only a light primary tells them apart.
    @DisplayName("The edges and lines drawn with a light primary are its edge, which has 3:1")
    @Test
    void testPrimaryEdgesAreVisible() {
        runOnFxThread(() -> {
            ListView<String> listView = selectedList("Selected");
            TableView<String> tableView = styled(cellSelectionTable(), Styles.BORDERED);
            TabPane tabPane = new TabPane(new Tab("Tab"));
            Pagination numbers = new Pagination(10);
            Pagination bullets = styled(new Pagination(10), Pagination.STYLE_CLASS_BULLET);
            Slider slider = new Slider();
            ToggleButton toggleButton = new ToggleButton("Toggle");
            toggleButton.setSelected(true);
            CheckBox checkBox = new CheckBox("Check");
            checkBox.setSelected(true);
            DatePicker datePicker = new DatePicker(otherDayThisMonth());
            Region probe = probe("-primary-edge");
            Stage stage = stage(ColorScheme.LIGHT, Theme.of(Palette.of(Color.web("#ffd700"))).stylesheets(),
                    new VBox(listView, tableView, tabPane, numbers, bullets, slider, toggleButton, checkBox,
                            datePicker, probe));
            Paint primaryEdge = fill(probe);
            state(listView, "focused");
            state(tableView, "focused");

            assertNotEquals(Color.web("#ffd700"), primaryEdge);
            assertEquals(primaryEdge, fills(region(listView, ".list-cell:selected")).getFirst());
            Region cell = region(tableView, ".table-cell:selected");
            assertEquals(primaryEdge, fills(cell).getFirst());
            assertEquals(primaryEdge, cell.getBorder().getStrokes().getFirst().getRightStroke());
            assertEquals(primaryEdge, fills(region(tabPane, ".tab:selected")).getFirst());
            assertEquals(primaryEdge, border(region(numbers, ".number-button:selected")));
            assertEquals(primaryEdge, fills(region(bullets, ".bullet-button:selected")).get(1));
            assertEquals(primaryEdge, fills(region(slider, ".thumb")).get(1));
            assertEquals(primaryEdge, border(toggleButton));
            assertEquals(primaryEdge, border(region(checkBox, ".box")));
            state(toggleButton, "focus-visible");
            assertEquals(primaryEdge, border(toggleButton));
            state(slider, "focus-visible");
            assertEquals(primaryEdge, fills(region(slider, ".thumb")).get(3));
            state(bullets, "focus-visible");
            assertEquals(primaryEdge, fills(region(bullets, ".bullet-button:selected")).get(3));

            datePicker.show();
            Parent popup = popupRoot(stage);
            Region selected = region(popup, ".selected");
            clearState(selected, "focused");
            assertEquals(primaryEdge, fill(region(popup, ".today")));
            assertEquals(primaryEdge, fill(selected));
            datePicker.hide();

            new ContextMenu(new MenuItem("Item")).show(stage);
            Region item = region(popupRoot(stage), ".menu-item");
            state(item, "focused");
            assertEquals(primaryEdge, fill(item));
        });
    }

    /// WCAG 1.4.11 for the graphics drawn with the primary, also when it is close to the background.
    @DisplayName("Graphics and selected states are visible for any primary")
    @ParameterizedTest
    @CsvSource({ "LIGHT, #ffd700", "LIGHT, #ffffff", "DARK, #1a1a1a", "LIGHT, #3b82f6" })
    void testPrimaryGraphicsAreVisibleForAnyPrimary(ColorScheme scheme, String primary) {
        runOnFxThread(() -> {
            RadioButton radioButton = new RadioButton("Radio");
            radioButton.setSelected(true);
            CheckBox checkBox = new CheckBox("Check");
            checkBox.setSelected(true);
            CheckBox indeterminate = new CheckBox("Indeterminate");
            indeterminate.setIndeterminate(true);
            ToggleButton toggleButton = new ToggleButton("Toggle");
            toggleButton.setSelected(true);
            Slider slider = new Slider();
            ProgressBar progressBar = new ProgressBar(0.5);
            ProgressBar indeterminateBar = new ProgressBar();
            ProgressIndicator progressIndicator = new ProgressIndicator(0.5);
            Pagination pagination = styled(new Pagination(10), Pagination.STYLE_CLASS_BULLET);
            TabPane tabPane = styled(new TabPane(new Tab("Tab")), TabPane.STYLE_CLASS_FLOATING);
            Hyperlink hyperlink = new Hyperlink("Link");
            Label label = styled(new Label("Label"), Styles.PRIMARY);
            DialogPane dialogPane = new DialogPane();
            dialogPane.setExpandableContent(new StackPane());
            Region primaryText = probe("-primary-text");
            VBox root = new VBox(radioButton, checkBox, indeterminate, toggleButton, slider, progressBar,
                    indeterminateBar, progressIndicator, pagination, tabPane, hyperlink, label, dialogPane,
                    primaryText);
            render(scheme, root, Theme.of(Palette.of(Color.web(primary))).stylesheets());

            Paint background = fill(root);
            // The text drawn with the primary uses -primary-text, which differs from it here
            assertNotEquals(Color.web(primary), fill(primaryText));
            for (Paint text : List.of(hyperlink.getTextFill(), label.getTextFill(),
                    textFill(dialogPane, ".details-button"))) {
                assertEquals(fill(primaryText), text);
                assertReadable(text, background);
            }
            Region dot = region(radioButton, ".dot");
            assertVisible(fills(dot).getLast(), fill(dot), fill(region(radioButton, ".radio")));
            // A click does not deselect it, so it keeps its fill
            for (String state : List.of("hover", "armed")) {
                state(radioButton, state);
                assertVisible(fills(dot).getLast(), fill(dot), fill(region(radioButton, ".radio")));
                clearState(radioButton, state);
            }
            for (CheckBox box : List.of(checkBox, indeterminate)) {
                assertVisible(border(region(box, ".box")), background);
                assertVisible(fill(region(box, ".mark")), fill(region(box, ".box")));
            }
            assertVisible(fill(toggleButton), border(toggleButton), background);
            // Also hovered and pressed, which move the fill but not the edge
            for (String state : List.of("hover", "armed")) {
                state(toggleButton, state);
                assertVisible(fill(toggleButton), border(toggleButton), background);
                clearState(toggleButton, state);
            }
            assertVisible(fills(region(slider, ".thumb")).get(1), background);
            Region bar = region(progressBar, ".bar");
            assertVisible(fills(bar).getLast(), fill(bar), fill(region(progressBar, ".track")));
            // The solid end of the gradients of an indeterminate bar
            List<Paint> gradients = fills(region(indeterminateBar, ".bar"));
            assertVisible(((LinearGradient) gradients.getLast()).getStops().getLast().getColor(),
                    ((LinearGradient) gradients.getFirst()).getStops().getLast().getColor(),
                    fill(region(indeterminateBar, ".track")));
            Region progress = region(progressIndicator, ".progress");
            assertVisible(fills(progress).getLast(), fill(progress), background);
            List<Paint> bullet = fills(region(pagination, ".bullet-button:selected"));
            assertVisible(bullet.getLast(), bullet.get(1), background);
            assertVisible(fill(region(tabPane, ".tab:selected")), fill(region(tabPane, ".tab-header-area")));
        });
    }

    private static Stream<Arguments> selectableControls() {
        return Stream.of(
                argumentSet("List view", (Supplier<Control>) () -> selectedList("Selected"), ".list-cell"),
                argumentSet("Table view", (Supplier<Control>) () -> selectFirst(table("Selected")),
                        ".table-row-cell"),
                argumentSet("Table view with cell selection", (Supplier<Control>) ThemedBaseTest::cellSelectionTable,
                        ".table-cell"));
    }
}
