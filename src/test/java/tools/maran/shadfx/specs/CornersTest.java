package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Pagination;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.Arguments.ArgumentSet;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import tools.maran.shadfx.Corners;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests for the corners of the rounded and the sharp stylesheet.
///
/// @author Marius Hanl
class CornersTest extends ThemedBaseTest {

    /// The radius inside the border of a rounded control.
    private static final double INNER_RADIUS = 7;
    /// The radius of the items in a popup and of the floating tabs.
    private static final double ITEM_RADIUS = 6;
    /// The style classes of the parts that stay round with sharp corners.
    private static final List<String> ROUND = List.of("radio", "dot", "bullet-button");
    /// The resting state and the states with radii of their own in Modena.
    private static final List<String> STATES = List.of("resting", "hover", "armed", "pressed", "selected", "focused",
            "focus-visible", "showing");

    @DisplayName("The corners follow the selected stylesheet")
    @ParameterizedTest
    @MethodSource("parts")
    void testCornersFollowTheSelectedStylesheet(Supplier<Region> control, String selector, CornerRadii background,
                                                CornerRadii border) {
        runOnFxThread(() -> {
            assertCorners(Corners.ROUNDED, control.get(), selector, background, border);
            assertCorners(Corners.SHARP, control.get(), selector, CornerRadii.EMPTY, CornerRadii.EMPTY);
        });
    }

    /// Every part of Modena that is rounded must be reset by the sharp stylesheet, not only the ones of [#parts()],
    /// also in the states Modena rounds differently. Radio buttons and pagination bullets stay round.
    @DisplayName("Sharp corners leave no part rounded, in no state")
    @ParameterizedTest
    @MethodSource("controls")
    void testSharpCornersLeaveNoPartRounded(Supplier<Region> control) {
        runOnFxThread(() -> {
            Region region = control.get();
            render(Corners.SHARP, new StackPane(region));
            List<Region> parts = Stream.concat(Stream.of(region), region.lookupAll("*").stream())
                    .filter(Region.class::isInstance)
                    .map(Region.class::cast)
                    .filter(part -> part.getStyleClass().stream().noneMatch(ROUND::contains))
                    .toList();

            for (String state : STATES) {
                parts.forEach(part -> part.pseudoClassStateChanged(PseudoClass.getPseudoClass(state), true));
                region.applyCss();
                List<String> rounded = parts.stream()
                        .filter(CornersTest::isRounded)
                        .map(part -> part.getStyleClass().toString())
                        .toList();
                assertEquals(List.of(), rounded, state);
                parts.forEach(part -> part.pseudoClassStateChanged(PseudoClass.getPseudoClass(state), false));
            }
        });
    }

    /// The radii are top left, top right, bottom right and bottom left. Without a style class, the default layout.
    @DisplayName("The parts of a spinner are rounded where they touch its corners, wherever the arrows are")
    @ParameterizedTest
    @CsvSource({ ", 7 0 0 7, 0 7 0 0, 0 0 7 0", "arrows-on-right-horizontal, 7 0 0 7, 0 7 7 0, 0 0 0 0",
            "arrows-on-left-vertical, 0 7 7 0, 7 0 0 0, 0 0 0 7",
            "arrows-on-left-horizontal, 0 7 7 0, 0 0 0 0, 7 0 0 7",
            "split-arrows-vertical, 0 0 0 0, 7 7 0 0, 0 0 7 7", "split-arrows-horizontal, 0 0 0 0, 0 7 7 0, 7 0 0 7" })
    void testSpinnerPartsFollowTheArrowPosition(String styleClass, String editor, String increment, String decrement) {
        runOnFxThread(() -> {
            Spinner<Integer> spinner = new Spinner<>(0, 10, 5);
            if (styleClass != null) {
                spinner.getStyleClass().add(styleClass);
            }
            render(Corners.ROUNDED, new StackPane(spinner));

            assertEquals(radii(editor), backgroundRadii(spinner.getEditor()));
            assertEquals(radii(increment), backgroundRadii(region(spinner, ".increment-arrow-button")));
            assertEquals(radii(decrement), backgroundRadii(region(spinner, ".decrement-arrow-button")));
        });
    }

    @DisplayName("A button group only rounds its outer corners, also of a split menu button in it")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testButtonGroupOnlyRoundsTheOuterCorners(Corners corners) {
        runOnFxThread(() -> {
            double radius = corners == Corners.ROUNDED ? corner(RADIUS) : 0;
            Button first = new Button("First");
            Button middle = new Button("Middle");
            Button last = new Button("Last");
            ToggleButton only = new ToggleButton("Only");
            SplitMenuButton firstSplit = new SplitMenuButton();
            SplitMenuButton middleSplit = new SplitMenuButton();
            SplitMenuButton lastSplit = new SplitMenuButton();
            render(corners, new VBox(styled(new HBox(first, middle, last), Styles.BUTTON_GROUP),
                    styled(new HBox(only), Styles.BUTTON_GROUP),
                    styled(new HBox(firstSplit, middleSplit, lastSplit), Styles.BUTTON_GROUP)));

            assertCorners(first, radius, 0, 0, radius);
            assertCorners(middle, 0, 0, 0, 0);
            assertCorners(last, 0, radius, radius, 0);
            assertCorners(only, radius, radius, radius, radius);
            assertCorners(region(firstSplit, ".label"), radius, 0, 0, radius);
            assertCorners(region(firstSplit, ".arrow-button"), 0, 0, 0, 0);
            assertCorners(region(middleSplit, ".label"), 0, 0, 0, 0);
            assertCorners(region(middleSplit, ".arrow-button"), 0, 0, 0, 0);
            assertCorners(region(lastSplit, ".label"), 0, 0, 0, 0);
            assertCorners(region(lastSplit, ".arrow-button"), 0, radius, radius, 0);
        });
    }

    @DisplayName("Only the outer corners of the accordion panes are rounded")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testAccordionRoundsOnlyTheOuterCorners(Corners corners) {
        runOnFxThread(() -> {
            double radius = corners == Corners.ROUNDED ? corner(RADIUS) : 0;
            TitledPane first = new TitledPane("First", new Label("Content"));
            TitledPane middle = new TitledPane("Middle", new Label("Content"));
            TitledPane last = new TitledPane("Last", new Label("Content"));
            Accordion accordion = new Accordion(first, middle, last);
            render(corners, new StackPane(accordion));

            assertCorners(region(first, ".title"), radius, radius, 0, 0);
            assertCorners(region(middle, ".title"), 0, 0, 0, 0);
            assertCorners(region(last, ".title"), 0, 0, radius, radius);

            last.setExpanded(true);
            accordion.applyCss();
            assertCorners(region(last, ".title"), 0, 0, 0, 0);

            Accordion single = new Accordion(new TitledPane("Single", new Label("Content")));
            render(corners, new StackPane(single));
            assertCorners(region(single.getPanes().getFirst(), ".title"), radius, radius, radius, radius);
        });
    }

    @DisplayName("The slider track stays within the slider, as the skin extends it by its radius")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testSliderTrackStaysWithinTheSlider(Corners corners) {
        runOnFxThread(() -> {
            Slider slider = new Slider();
            render(corners, new StackPane(slider));

            Bounds track = slider.lookup(".track").getBoundsInParent();
            assertTrue(track.getMinX() >= 0 && track.getMaxX() <= slider.getWidth(), track::toString);
        });
    }

    @DisplayName("Pagination bullets stay separate circles")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testPaginationBulletsStaySeparateCircles(Corners corners) {
        runOnFxThread(() -> {
            Pagination pagination = styled(new Pagination(10), Pagination.STYLE_CLASS_BULLET);
            render(corners, new StackPane(pagination));

            List<ToggleButton> bullets = pagination.lookupAll(".bullet-button").stream()
                    .map(ToggleButton.class::cast)
                    .toList();
            assertTrue(bullets.size() > 1);

            for (ToggleButton bullet : bullets) {
                BackgroundFill fill = bullet.getBackground().getFills().getLast();
                assertEquals(bullet.isSelected() ? new Insets(7) : new Insets(6), fill.getInsets());
                // A circle in both corners: the radius is at least half the filled size
                assertTrue(fill.getRadii().getTopLeftHorizontalRadius() >= (bullet.getWidth() - 12) / 2);
            }
        });
    }

    /// The frame of the selected floating tab is in the parts of [#testCornersFollowTheSelectedStylesheet].
    @DisplayName("The fill of a selected floating tab is rounded within its frame")
    @Test
    void testSelectedFloatingTabFillIsRoundedWithinItsFrame() {
        runOnFxThread(() -> {
            TabPane tabPane = floatingTabPane();
            render(Corners.ROUNDED, new StackPane(tabPane));

            assertEquals(new CornerRadii(corner(ITEM_RADIUS - 1)),
                    region(tabPane, ".tab:selected").getBackground().getFills().getLast().getRadii());
        });
    }

    /// Whether a visible fill or stroke of the region is rounded.
    private static boolean isRounded(Region region) {
        Stream<CornerRadii> background = region.getBackground() == null ? Stream.empty()
                : region.getBackground().getFills().stream()
                        .filter(fill -> visible(fill.getFill()))
                        .map(BackgroundFill::getRadii);
        Stream<CornerRadii> border = region.getBorder() == null ? Stream.empty()
                : region.getBorder().getStrokes().stream()
                        .filter(stroke -> Stream.of(stroke.getTopStroke(), stroke.getRightStroke(),
                                stroke.getBottomStroke(), stroke.getLeftStroke()).anyMatch(CornersTest::visible))
                        .map(BorderStroke::getRadii);
        return Stream.concat(background, border).anyMatch(radii -> !radii.equals(CornerRadii.EMPTY));
    }

    private static boolean visible(Paint paint) {
        return !(paint instanceof Color color) || color.getOpacity() > 0;
    }

    private static void render(Corners corners, Parent root) {
        render(ColorScheme.LIGHT, root, Theme.of(Palette.of()).withCorners(corners).stylesheets());
    }

    /// Asserts the corners of the background and the border, of the part with the selector if there is one.
    private static void assertCorners(Corners corners, Region control, String selector, CornerRadii background,
                                      CornerRadii border) {
        render(corners, new StackPane(control));
        Region region = partOf(control, selector);
        // A part without a background shows its corners when hovered
        if (region.getBackground() == null) {
            state(region, "hover");
        }

        assertTrue(region.getBackground() != null || region.getBorder() != null, "No corners to assert");
        if (region.getBackground() != null) {
            assertEquals(background, backgroundRadii(region));
        }
        if (region.getBorder() != null) {
            assertEquals(border, borderRadii(region));
        }
    }

    private static void assertCorners(Region region, double topLeft, double topRight, double bottomRight,
                                      double bottomLeft) {
        CornerRadii radii = new CornerRadii(topLeft, topRight, bottomRight, bottomLeft, false);

        assertEquals(radii, backgroundRadii(region));
        assertEquals(radii, borderRadii(region));
    }

    private static CornerRadii radii(String corners) {
        double[] radii = Stream.of(corners.split(" "))
                .mapToDouble(radius -> corner(Double.parseDouble(radius)))
                .toArray();
        return new CornerRadii(radii[0], radii[1], radii[2], radii[3], false);
    }

    private static Arguments part(String name, Supplier<Region> control, String selector, CornerRadii radii) {
        return part(name, control, selector, radii, radii);
    }

    private static Arguments part(String name, Supplier<Region> control, String selector, CornerRadii background,
                                  CornerRadii border) {
        return argumentSet(name, control, selector, background, border);
    }

    private static Stream<Arguments> parts() {
        CornerRadii all = new CornerRadii(corner(RADIUS));
        CornerRadii top = new CornerRadii(corner(RADIUS), corner(RADIUS), 0, 0, false);
        CornerRadii bottom = new CornerRadii(0, 0, corner(RADIUS), corner(RADIUS), false);
        CornerRadii left = new CornerRadii(corner(RADIUS), 0, 0, corner(RADIUS), false);
        CornerRadii right = new CornerRadii(0, corner(RADIUS), corner(RADIUS), 0, false);
        CornerRadii innerLeft = new CornerRadii(corner(INNER_RADIUS), 0, 0, corner(INNER_RADIUS), false);
        CornerRadii innerRight = new CornerRadii(0, corner(INNER_RADIUS), corner(INNER_RADIUS), 0, false);
        CornerRadii item = new CornerRadii(corner(ITEM_RADIUS));
        CornerRadii round = new CornerRadii(em());

        return Stream.of(
                part("Button", () -> new Button("Button"), null, all),
                part("Toggle button", () -> new ToggleButton("Toggle"), null, all),
                part("Left toggle pill", () -> styled(new ToggleButton("Left"), "left-pill"), null, left),
                part("Center toggle pill", () -> styled(new ToggleButton("Center"), "center-pill"), null,
                        CornerRadii.EMPTY),
                part("Right toggle pill", () -> styled(new ToggleButton("Right"), "right-pill"), null, right),
                part("Left button pill", () -> styled(new Button("Left"), "left-pill"), null, left),
                part("Center button pill", () -> styled(new Button("Center"), "center-pill"), null,
                        CornerRadii.EMPTY),
                part("Right button pill", () -> styled(new Button("Right"), "right-pill"), null, right),
                part("Hyperlink", () -> new Hyperlink("Hyperlink"), null, all),
                part("Menu button", () -> new MenuButton("Menu"), null, all),
                part("Menu bar button", () -> new MenuBar(new Menu("Menu")), ".menu-button", CornerRadii.EMPTY, all),
                part("Split menu button label", SplitMenuButton::new, ".label", left),
                part("Split menu button arrow", SplitMenuButton::new, ".arrow-button", right),
                part("Text field", TextField::new, null, all),
                part("Password field", PasswordField::new, null, all),
                part("Text area", TextArea::new, null, all),
                part("Text area viewport", TextArea::new, ".viewport", new CornerRadii(corner(INNER_RADIUS))),
                part("Combo box", ComboBox<String>::new, null, all),
                part("Editable combo box", ThemedBaseTest::editableComboBox, null, all),
                part("Editable combo box editor", ThemedBaseTest::editableComboBox, ".text-field", innerLeft, all),
                part("Editable combo box arrow", ThemedBaseTest::editableComboBox, ".arrow-button", innerRight),
                part("Choice box", ChoiceBox<String>::new, null, all),
                part("Color picker", ColorPicker::new, null, all),
                part("Date picker", DatePicker::new, null, all),
                part("Date picker editor", DatePicker::new, ".text-field", innerLeft, all),
                part("Date picker arrow", DatePicker::new, ".arrow-button", innerRight),
                part("Spinner", Spinner<Integer>::new, null, all),
                part("Check box", () -> new CheckBox("Check"), ".box", new CornerRadii(corner(CHECK_BOX_RADIUS))),
                // The fill of a selected check box is drawn within its border
                part("Selected check box", () -> {
                    CheckBox checkBox = new CheckBox("Check");
                    checkBox.setSelected(true);
                    return checkBox;
                }, ".box", new CornerRadii(corner(CHECK_BOX_RADIUS - 1)), new CornerRadii(corner(CHECK_BOX_RADIUS))),
                part("Indeterminate check box", () -> {
                    CheckBox checkBox = new CheckBox("Check");
                    checkBox.setIndeterminate(true);
                    return checkBox;
                }, ".box", new CornerRadii(corner(CHECK_BOX_RADIUS - 1)), new CornerRadii(corner(CHECK_BOX_RADIUS))),
                part("Titled pane title", () -> new TitledPane("Title", new Label("Content")), ".title", top),
                part("Collapsed titled pane title", ThemedBaseTest::collapsedTitledPane, ".title", all),
                part("Tab", ThemedBaseTest::overflowTabPane, ".tab", CornerRadii.EMPTY, all),
                part("Tab overflow button", ThemedBaseTest::overflowTabPane, ".tab-down-button", all),
                part("Floating tab bar", ThemedBaseTest::floatingTabPane, ".tab-header-area", all),
                part("Tool bar overflow button", ThemedBaseTest::overflowToolBar, ".tool-bar-overflow-button", all),
                part("Dialog details button", CornersTest::detailsDialogPane, ".details-button", all),
                part("Floating tab", ThemedBaseTest::floatingTabPane, ".tab", item, all),
                part("Scroll bar thumb", ScrollBar::new, ".thumb", round),
                part("Slider track", Slider::new, ".track", new CornerRadii(scaled(Font.getDefault(), 0.25))),
                part("Slider thumb", Slider::new, ".thumb", round),
                part("Progress bar track", () -> new ProgressBar(0.5), ".track", round),
                part("Progress bar", () -> new ProgressBar(0.5), ".bar", round),
                part("Line chart legend symbol", () -> chart(new LineChart<>(new NumberAxis(), new NumberAxis())),
                        ".chart-legend-item-symbol", new CornerRadii(corner(2))),
                part("Area chart legend symbol", () -> chart(new AreaChart<>(new NumberAxis(), new NumberAxis())),
                        ".chart-legend-item-symbol", new CornerRadii(corner(2))),
                part("Bar chart legend symbol", () -> chart(new BarChart<>(new CategoryAxis(), new NumberAxis())),
                        ".chart-legend-item-symbol", new CornerRadii(corner(2))),
                part("Bubble chart legend symbol", () -> chart(new BubbleChart<>(new NumberAxis(), new NumberAxis())),
                        ".chart-legend-item-symbol", new CornerRadii(corner(2))),
                part("Pie chart legend symbol",
                        () -> new PieChart(FXCollections.observableArrayList(new PieChart.Data("Slice", 1))),
                        ".chart-legend-item-symbol", new CornerRadii(corner(2))),
                part("Context menu", () -> popup("context-menu", "menu-item"), null, all),
                part("Choice box popup", () -> styled(new StackPane(popup("context-menu")), "choice-box"),
                        ".context-menu", all),
                part("Menu item", () -> popup("context-menu", "menu-item"), ".menu-item", item),
                part("Context menu scroll arrow", () -> popup("context-menu", "scroll-arrow"), ".scroll-arrow", item),
                part("Combo box popup", CornersTest::comboBoxPopup, ".list-view", all),
                part("Combo box popup cell", CornersTest::comboBoxPopup, ".list-cell", item),
                part("Color palette", () -> popup("color-palette"), null, all),
                part("Date picker popup", () -> popup("date-picker-popup"), null, all),
                // In the 0.85em font of Modena
                part("Tooltip", () -> popup("tooltip"), null, new CornerRadii(corner(Font.font(em() * 0.85), RADIUS))));
    }

    private static Stream<Arguments> controls() {
        Stream<Arguments> others = Stream.of(
                argumentSet("Split color picker", (Supplier<Region>) () -> styled(new ColorPicker(),
                        ColorPicker.STYLE_CLASS_SPLIT_BUTTON)),
                argumentSet("List view", (Supplier<Region>) () -> new ListView<>(
                        FXCollections.observableArrayList("Item"))),
                argumentSet("Date picker content",
                        (Supplier<Region>) () -> (Region) new DatePickerSkin(new DatePicker()).getPopupContent()),
                argumentSet("Accordion",
                        (Supplier<Region>) () -> new Accordion(new TitledPane("Title", new Label("Content")))),
                argumentSet("Pagination", (Supplier<Region>) () -> new Pagination(5)));
        return Stream.concat(parts().map(part -> argumentSet(((ArgumentSet) part).getName(), part.get()[0])),
                others);
    }

    /// A region with the style class of a popup and its children, as the corners only depend on these.
    private static Region popup(String styleClass, String... children) {
        StackPane popup = styled(new StackPane(), styleClass);
        for (String child : children) {
            popup.getChildren().add(styled(new StackPane(), child));
        }
        return popup;
    }

    private static Region comboBoxPopup() {
        return styled(new StackPane(new ListView<>(FXCollections.observableArrayList("Item"))), "combo-box-popup");
    }

    private static DialogPane detailsDialogPane() {
        DialogPane dialogPane = new DialogPane();
        dialogPane.setExpandableContent(new StackPane());
        return dialogPane;
    }

    private static <X> XYChart<X, Number> chart(XYChart<X, Number> chart) {
        chart.getData().add(new XYChart.Series<>("Series", FXCollections.observableArrayList()));
        return chart;
    }
}
