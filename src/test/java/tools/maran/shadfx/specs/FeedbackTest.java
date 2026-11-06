package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;
import static tools.maran.shadfx.Wcag.contrast;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Pagination;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Every control shows its keyboard focus (WCAG 2.4.7), its hover, its pressed and its showing state, compared by the
/// rendered pixels. Focus must reach 3:1 (WCAG 2.4.13), hover [#HOVER_CONTRAST], pressed and showing
/// [#ARMED_CONTRAST] between the pixels before and after.
///
/// @author Marius Hanl
class FeedbackTest extends ThemedBaseTest {

    private static final double FOCUS_CONTRAST = 3;

    private static final List<String> FOCUS = List.of("focused", "focus-visible", "focus-within", "contains-focus");

    private static final List<String> HOVER = List.of("hover");

    private static final List<String> PRESSED = List.of("armed", "pressed");

    private static final List<String> SHOWING = List.of("showing");

    /// More than a caret or anti-aliased edges, less than the cross of a tab close button.
    private static final int MIN_PIXELS = 30;

    /// Both schemes, and a dark mid-tone background, which leaves the derived colors little room.
    private static final List<Look> LOOKS = List.of(new Look(ColorScheme.LIGHT, Palette.of()),
            new Look(ColorScheme.DARK, Palette.of()), new Look(ColorScheme.DARK, Palette.of()
                    .withBackground(Color.WHITE, Color.web("#606060"))
                    .withForeground(Color.web("#0a0a0a"), Color.WHITE)));

    @DisplayName("The keyboard focus is visible")
    @ParameterizedTest
    @MethodSource("focusableControls")
    void testFocusIsVisible(Supplier<Region> control, String selector) {
        assertChangesLook(control, selector, FOCUS, FOCUS_CONTRAST);
    }

    @DisplayName("The hover state is visible")
    @ParameterizedTest
    @MethodSource("hoverableControls")
    void testHoverIsVisible(Supplier<Region> control, String selector) {
        assertChangesLook(control, selector, HOVER, HOVER_CONTRAST);
    }

    @DisplayName("The pressed state is visible")
    @ParameterizedTest
    @MethodSource("pressableControls")
    void testPressedIsVisible(Supplier<Region> control, String selector) {
        assertChangesLook(control, selector, PRESSED, ARMED_CONTRAST);
    }

    @DisplayName("The showing state of a control with a popup is visible")
    @ParameterizedTest
    @MethodSource("showingControls")
    void testShowingIsVisible(Supplier<Region> control, String selector) {
        assertChangesLook(control, selector, SHOWING, ARMED_CONTRAST);
    }

    private static void assertChangesLook(Supplier<Region> control, String selector, List<String> pseudoClasses,
                                          double minimum) {
        runOnFxThread(() -> {
            for (Look look : LOOKS) {
                Stage stage = stage(look.scheme(), Theme.of(look.palette()).stylesheets());
                StackPane root = (StackPane) stage.getScene().getRoot();
                root.setMinSize(400, 300);
                // Added after showing, as the headless pointer hovers what is under it when the stage shows
                Region region = control.get();
                root.getChildren().add(region);
                stage.sizeToScene();
                applyCssAndLayout(root);

                int[] before = pixels(root);
                Node target = partOf(region, selector);
                pseudoClasses.forEach(pseudoClass -> target.pseudoClassStateChanged(
                        PseudoClass.getPseudoClass(pseudoClass), true));
                root.applyCss();
                root.layout();

                int changed = changed(before, pixels(root), minimum);
                assertTrue(changed >= MIN_PIXELS, () -> "%s: %d pixels change by %.2f:1, %d needed"
                        .formatted(look, changed, minimum, MIN_PIXELS));
                stage.hide();
            }
        });
    }

    private record Look(ColorScheme scheme, Palette palette) {
    }

    /// The number of pixels that change by at least the contrast (WCAG).
    private static int changed(int[] before, int[] after, double minimum) {
        int changed = 0;
        for (int i = 0; i < before.length; i++) {
            if (before[i] != after[i] && contrast(argb(before[i]), argb(after[i])) >= minimum) {
                changed++;
            }
        }
        return changed;
    }

    private static Color argb(int argb) {
        return Color.rgb(argb >> 16 & 0xff, argb >> 8 & 0xff, argb & 0xff);
    }

    private static int[] pixels(Region root) {
        WritableImage image = root.snapshot(null, null);
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        int[] pixels = new int[width * height];
        image.getPixelReader().getPixels(0, 0, width, height,
                PixelFormat.getIntArgbInstance(), pixels, 0, width);
        return pixels;
    }

    private static Region datePickerPopup() {
        return (Region) new DatePickerSkin(new DatePicker()).getPopupContent();
    }

    private static ToggleButton selected(ToggleButton button) {
        button.setSelected(true);
        return button;
    }

    private static CheckBox selected(CheckBox checkBox) {
        checkBox.setSelected(true);
        return checkBox;
    }

    private static Arguments control(String name, Supplier<Region> control) {
        return control(name, control, null);
    }

    private static Arguments control(String name, Supplier<Region> control, String selector) {
        return argumentSet(name, control, selector);
    }

    private static Stream<Arguments> buttons() {
        return Stream.of(
                control("Button", () -> new Button("Button")),
                control("Toggle button", () -> new ToggleButton("Toggle")),
                control("Selected toggle button", () -> selected(new ToggleButton("Toggle"))),
                control("Ghost toggle button", () -> styled(new ToggleButton("Ghost"), Styles.GHOST)),
                control("Selected ghost toggle button",
                        () -> styled(selected(new ToggleButton("Ghost")), Styles.GHOST)),
                control("Hyperlink", () -> new Hyperlink("Hyperlink")),
                control("Menu button", () -> new MenuButton("Menu")),
                control("Check box", () -> new CheckBox("Check")),
                control("Selected check box", () -> selected(new CheckBox("Check"))),
                control("Radio button", () -> new RadioButton("Radio")));
    }

    private static Stream<Arguments> pressableParts() {
        return Stream.of(
                control("Ghost button in a tool bar", () -> new ToolBar(styled(new Button("Ghost"), Styles.GHOST)),
                        ".ghost"),
                control("Split menu button arrow", SplitMenuButton::new, ".arrow-button"),
                control("Spinner arrow", Spinner<Integer>::new, ".increment-arrow-button"),
                control("Date picker arrow", DatePicker::new, ".arrow-button"),
                control("Editable combo box arrow", ThemedBaseTest::editableComboBox, ".arrow-button"),
                control("Slider thumb", Slider::new, ".thumb"),
                control("Scroll bar thumb", ScrollBar::new, ".thumb"),
                control("Tab overflow button", ThemedBaseTest::overflowTabPane, ".tab-down-button"),
                control("Tool bar overflow button", ThemedBaseTest::overflowToolBar, ".tool-bar-overflow-button"),
                control("Pagination bullet", () -> styled(new Pagination(5, 2), Pagination.STYLE_CLASS_BULLET),
                        ".bullet-button"),
                control("Pagination page button", () -> new Pagination(5, 2), ".number-button"),
                control("Pagination arrow", () -> new Pagination(5, 2), ".left-arrow-button"),
                control("Date picker month button", FeedbackTest::datePickerPopup, ".spinner > .button"));
    }

    /// The split menu button and the titled pane are hovered per part.
    private static Stream<Arguments> hoverableControls() {
        return Stream.of(buttons(), pressableParts(), Stream.of(
                control("Split menu button", SplitMenuButton::new, ".label"),
                control("Titled pane", () -> new TitledPane("Title", null), ".title"),
                control("Combo box", ComboBox<String>::new),
                control("Choice box", ChoiceBox<String>::new),
                control("Color picker", ColorPicker::new),
                control("Menu bar button", () -> new MenuBar(new Menu("Menu")), ".menu-button"),
                control("Unselected tab", () -> {
                    Tab tab = new Tab("Other");
                    tab.getStyleClass().add("other");
                    return new TabPane(new Tab("Selected"), tab);
                }, ".other"),
                control("Floating unselected tab", () -> {
                    Tab tab = new Tab("Other");
                    tab.getStyleClass().add("other");
                    return styled(new TabPane(new Tab("Selected"), tab), TabPane.STYLE_CLASS_FLOATING);
                }, ".other"),
                control("Tab close button", () -> new TabPane(new Tab("Tab")), ".tab-close-button"),
                control("Context menu scroll arrow",
                        () -> styled(new StackPane(styled(new StackPane(), "scroll-arrow")), "context-menu"),
                        ".scroll-arrow"),
                control("Combo box popup cell", () -> styled(new StackPane(new ListView<>(
                        FXCollections.observableArrayList("Item"))), "combo-box-popup"), ".list-cell"),
                control("Date cell", FeedbackTest::datePickerPopup, ".day-cell"))).flatMap(stream -> stream);
    }

    private static Stream<Arguments> focusableControls() {
        return Stream.concat(buttons(), Stream.of(
                control("Split menu button", SplitMenuButton::new),
                control("Text field", TextField::new),
                control("Password field", PasswordField::new),
                control("Text area", TextArea::new),
                control("Combo box", ComboBox<String>::new),
                control("Editable combo box", ThemedBaseTest::editableComboBox),
                control("Choice box", ChoiceBox<String>::new),
                control("Color picker", ColorPicker::new),
                control("Date picker", DatePicker::new),
                control("Spinner", Spinner<Integer>::new),
                control("Slider", Slider::new),
                control("List view", () -> new ListView<>(FXCollections.observableArrayList("Item"))),
                control("Empty list view", ListView<String>::new),
                control("Empty tree view", TreeView<String>::new),
                control("Empty table view", ThemedBaseTest::table),
                control("Empty tree table view", () -> {
                    TreeTableView<String> treeTableView = new TreeTableView<>();
                    treeTableView.getColumns().add(new TreeTableColumn<>("Column"));
                    return treeTableView;
                }),
                control("Table view", () -> table("Item")),
                control("Tree view", () -> new TreeView<>(new TreeItem<>("Item"))),
                control("Tab pane", () -> new TabPane(new Tab("Tab"))),
                control("Titled pane", () -> new TitledPane("Title", null)),
                control("Accordion", () -> new Accordion(new TitledPane("Title", null)), ".titled-pane"),
                control("Pagination", Pagination::new),
                control("Menu bar", () -> new MenuBar(new Menu("Menu")), ".menu-button"),
                control("Tool bar overflow button", ThemedBaseTest::overflowToolBar, ".tool-bar-overflow-button")));
    }

    private static Stream<Arguments> pressableControls() {
        return Stream.of(buttons(), pressableParts(), Stream.of(
                control("Titled pane", () -> new TitledPane("Title", null), ".title"),
                control("Split menu button", SplitMenuButton::new),
                control("Combo box", ComboBox<String>::new),
                control("Color picker", ColorPicker::new))).flatMap(stream -> stream);
    }

    private static Stream<Arguments> showingControls() {
        return Stream.of(
                control("Menu button", () -> new MenuButton("Menu")),
                control("Split menu button", SplitMenuButton::new),
                control("Combo box", ComboBox<String>::new),
                control("Choice box", ChoiceBox<String>::new),
                control("Color picker", ColorPicker::new),
                control("Menu bar button", () -> new MenuBar(new Menu("Menu")), ".menu-button"));
    }
}
