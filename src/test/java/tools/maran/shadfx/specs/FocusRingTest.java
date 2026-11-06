package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Pagination;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Corners;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests for the focus ring (WCAG 2.4.7 and 2.4.13).
///
/// @author Marius Hanl
class FocusRingTest extends ThemedBaseTest {

    private static final double RING_WIDTH = 3;
    /// The radius of the focus ring around a rounded control.
    private static final double RING_RADIUS = RADIUS + RING_WIDTH;

    @DisplayName("The focus ring of an accordion pane follows the outer corners")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testAccordionFocusRingFollowsTheOuterCorners(Corners corners) {
        runOnFxThread(() -> {
            double radius = corners == Corners.ROUNDED ? corner(RING_RADIUS) : 0;
            TitledPane first = new TitledPane("First", new Label("Content"));
            TitledPane middle = new TitledPane("Middle", new Label("Content"));
            TitledPane last = new TitledPane("Last", new Label("Content"));
            TitledPane only = new TitledPane("Only", new Label("Content"));
            render(ColorScheme.LIGHT, new VBox(new Accordion(first, middle, last), new Accordion(only)),
                    Theme.of(Palette.of()).withCorners(corners).stylesheets());

            for (Node node : List.of(first, middle, last, only)) {
                state(node, "focus-visible");
            }

            assertRing(region(first, ".title"), new CornerRadii(radius, radius, 0, 0, false));
            assertRing(region(middle, ".title"), CornerRadii.EMPTY);
            assertRing(region(last, ".title"), new CornerRadii(0, 0, radius, radius, false));
            assertRing(region(only, ".title"), new CornerRadii(radius));

            // An expanded pane is square toward its content
            for (TitledPane pane : List.of(middle, last)) {
                pane.setExpanded(true);
                pane.applyCss();
                assertRing(region(pane, ".title"), CornerRadii.EMPTY);
            }
            only.setExpanded(true);
            only.applyCss();
            assertRing(region(only, ".title"), new CornerRadii(radius, radius, 0, 0, false));
        });
    }

    @DisplayName("The accordion leaves room for the focus ring of its panes, as it clips to its bounds")
    @Test
    void testAccordionLeavesRoomForTheFocusRing() {
        runOnFxThread(() -> {
            TitledPane pane = new TitledPane("Title", new Label("Content"));
            Accordion accordion = new Accordion(pane);
            render(ColorScheme.LIGHT, new StackPane(accordion));
            Region title = region(pane, ".title");
            Insets insets = title.getInsets();
            state(pane, "focus-visible");
            BorderStroke ring = title.getBorder().getStrokes().getLast();

            // The ring does not move the title
            assertEquals(insets, title.getInsets());
            assertEquals(new Insets(ring.getWidths().getTop()), accordion.getPadding());
            assertEquals(new Insets(-ring.getWidths().getTop()), ring.getInsets());
        });
    }

    @DisplayName("The focus ring of a button group follows the outer corners")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testButtonGroupFocusRingFollowsTheOuterCorners(Corners corners) {
        runOnFxThread(() -> {
            double radius = corners == Corners.ROUNDED ? corner(RING_RADIUS) : 0;
            Button first = new Button("First");
            Button middle = new Button("Middle");
            Button last = new Button("Last");
            HBox group = styled(new HBox(first, middle, last), Styles.BUTTON_GROUP);
            ToggleButton only = new ToggleButton("Only");
            SplitMenuButton firstSplit = new SplitMenuButton();
            SplitMenuButton middleSplit = new SplitMenuButton();
            SplitMenuButton lastSplit = new SplitMenuButton();
            SplitMenuButton onlySplit = new SplitMenuButton();
            render(ColorScheme.LIGHT, new HBox(group, styled(new HBox(only), Styles.BUTTON_GROUP),
                            styled(new HBox(firstSplit, middleSplit, lastSplit), Styles.BUTTON_GROUP),
                            styled(new HBox(onlySplit), Styles.BUTTON_GROUP)),
                    Theme.of(Palette.of()).withCorners(corners).stylesheets());

            for (Node node : List.of(first, middle, last, only, firstSplit, middleSplit, lastSplit, onlySplit)) {
                state(node, "focus-visible");
            }

            assertRing(first, new CornerRadii(radius, 0, 0, radius, false));
            assertRing(middle, CornerRadii.EMPTY);
            assertRing(last, new CornerRadii(0, radius, radius, 0, false));
            assertRing(only, new CornerRadii(radius));
            // A split menu button has the ring as its only border
            assertEquals(new CornerRadii(radius, 0, 0, radius, false), borderRadii(firstSplit));
            assertEquals(CornerRadii.EMPTY, borderRadii(middleSplit));
            assertEquals(new CornerRadii(0, radius, radius, 0, false), borderRadii(lastSplit));
            assertEquals(new CornerRadii(radius), borderRadii(onlySplit));
        });
    }

    @DisplayName("The square at the keyboard position of the color palette has a 2px ring")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testColorPaletteSquareHasA2pxRing(ColorScheme scheme) {
        runOnFxThread(() -> {
            Region square = region(showPopup(scheme, new ColorPicker()), ".hover-square");
            BorderStroke ring = square.getBorder().getStrokes().getFirst();

            assertEquals(Colors.of(scheme).ring(), ring.getTopStroke());
            assertEquals(2, ring.getWidths().getTop());
            assertEquals(-3, ring.getInsets().getTop());
            assertEquals(Colors.of(scheme).background(), fills(square).getLast());
        });
    }

    @DisplayName("The month and year buttons of the date picker popup have a focus ring")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testDatePickerMonthAndYearButtonsHaveAFocusRing(ColorScheme scheme) {
        runOnFxThread(() -> {
            Parent popup = showPopup(scheme, new DatePicker(DATE));
            Set<Node> buttons = popup.lookupAll(".month-year-pane > .spinner > .button");
            assertEquals(4, buttons.size());
            for (Node button : buttons) {
                state(button, "focused", "focus-visible");
                assertRing((Region) button, new CornerRadii(corner(RING_RADIUS)));
            }
        });
    }

    @DisplayName("The focus ring is a second border outside, with the corners of the stylesheet, in both color schemes")
    @ParameterizedTest
    @MethodSource("ringControlsWithSchemes")
    void testFocusRingIsASecondBorderOutsideTheBounds(Supplier<Region> control, String selector, String focus,
                                                      CornerRadii radii, ColorScheme scheme) {
        runOnFxThread(() -> {
            assertSecondBorder(scheme, Corners.ROUNDED, control.get(), selector, focus, radii);
            assertSecondBorder(scheme, Corners.SHARP, control.get(), selector, focus, CornerRadii.EMPTY);
        });
    }

    @DisplayName("A control without a border draws the focus ring as its only border")
    @ParameterizedTest
    @MethodSource("borderlessControls")
    void testFocusRingIsTheOnlyBorder(Supplier<Region> control, String selector) {
        runOnFxThread(() -> {
            Region region = control.get();
            render(ColorScheme.LIGHT, new StackPane(region));
            Region button = partOf(region, selector);
            state(button, "focus-visible");

            assertEquals(1, button.getBorder().getStrokes().size());
            assertRing(button, new CornerRadii(corner(RING_RADIUS)));
            assertEquals(-1, button.getViewOrder());
        });
    }

    @DisplayName("A focused control in a cell has a 2px ring that does not change its insets, as the cell clips")
    @ParameterizedTest
    @ValueSource(strings = { "table-cell", "tree-table-cell", "list-cell", "tree-cell" })
    void testFocusRingOfAControlInACellIsInside(String cellClass) {
        runOnFxThread(() -> {
            Map<Region, String> controls = Map.of(new TextField(), "focused", new ComboBox<String>(), "focus-visible",
                    new ChoiceBox<String>(), "focus-visible", new Spinner<Integer>(), "contains-focus", new TextArea(),
                    "focused");
            VBox cell = styled(new VBox(), cellClass);
            cell.getChildren().addAll(controls.keySet());
            render(ColorScheme.LIGHT, cell);

            controls.forEach((control, focus) -> {
                Background background = control.getBackground();
                Insets insets = control.getInsets();
                state(control, focus);

                List<BorderStroke> strokes = control.getBorder().getStrokes();
                assertEquals(1, strokes.size(), control::toString);
                assertEquals(Colors.LIGHT.ring(), strokes.getFirst().getTopStroke());
                assertEquals(new BorderWidths(2), strokes.getFirst().getWidths());
                assertEquals(insets, control.getInsets(), control::toString);
                // Their content covers a ring in the fill
                if (control instanceof Spinner || control instanceof TextArea) {
                    assertEquals(Insets.EMPTY, strokes.getFirst().getInsets());
                } else {
                    assertEquals(background, control.getBackground(), control::toString);
                    assertEquals(insets(control), List.of(strokes.getFirst().getInsets()), control::toString);
                }
            });
        });
    }

    @DisplayName("A focused text area that fills a tab, a split pane item or a titled pane has the ring inside")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testFocusRingOfATextAreaInATabSplitOrTitledPaneIsInside(Corners corners) {
        runOnFxThread(() -> {
            double radius = corners == Corners.ROUNDED ? corner(RADIUS) : 0;
            TextArea inTab = new TextArea();
            TextArea inFloatingTab = new TextArea();
            TextArea inSplitPane = new TextArea();
            TextArea inTitledPane = new TextArea();
            render(ColorScheme.LIGHT, new VBox(new TabPane(new Tab("Tab", inTab)),
                            styled(new TabPane(new Tab("Tab", inFloatingTab)), TabPane.STYLE_CLASS_FLOATING),
                            new SplitPane(inSplitPane), new TitledPane("Title", inTitledPane)),
                    Theme.of(Palette.of()).withCorners(corners).stylesheets());

            for (TextArea textArea : List.of(inTab, inFloatingTab, inSplitPane, inTitledPane)) {
                // The scroll pane starts inside the ring, which does not move the text
                assertEquals(new Insets(3), textArea.getInsets());
                state(textArea, "focused");
                assertEquals(new Insets(3), textArea.getInsets());

                assertEquals(1, textArea.getBorder().getStrokes().size());
                BorderStroke ring = textArea.getBorder().getStrokes().getFirst();
                assertEquals(Colors.LIGHT.ring(), ring.getTopStroke());
                assertEquals(new BorderWidths(RING_WIDTH), ring.getWidths());
                assertEquals(Insets.EMPTY, ring.getInsets());
                boolean square = textArea == inSplitPane || textArea == inTitledPane;
                assertEquals(new CornerRadii(square ? 0 : radius), ring.getRadii());
            }
        });
    }

    @DisplayName("The inner border of a focused button keeps the color of its variant")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testFocusedButtonKeepsTheBorderOfItsVariant(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ToggleButton selected = new ToggleButton("Selected");
            selected.setSelected(true);
            ToggleButton selectedGhost = styled(new ToggleButton("Selected ghost"), Styles.GHOST);
            selectedGhost.setSelected(true);
            Button defaultButton = defaultButton();
            Map<Region, Color> borders = Map.ofEntries(
                    Map.entry(new Button("Button"), colors.outline()),
                    Map.entry(defaultButton, colors.primary()),
                    Map.entry(styled(new MenuButton("Menu"), Styles.PRIMARY), colors.primary()),
                    Map.entry(styled(new Button("Primary"), Styles.PRIMARY), colors.primary()),
                    Map.entry(styled(new Button("Secondary"), Styles.SECONDARY), colors.muted()),
                    Map.entry(styled(new Button("Outline"), Styles.OUTLINE), colors.outline()),
                    Map.entry(styled(new MenuButton("Outline menu"), Styles.OUTLINE), colors.outline()),
                    Map.entry(styled(new Button("Ghost"), Styles.GHOST), Color.TRANSPARENT),
                    Map.entry(styled(new Button("Destructive"), Styles.DESTRUCTIVE), colors.destructive()),
                    Map.entry(new ToggleButton("Toggle"), colors.outline()),
                    Map.entry(styled(new ToggleButton("Ghost toggle"), Styles.GHOST), Color.TRANSPARENT),
                    Map.entry(selected, colors.primaryEdge()),
                    Map.entry(selectedGhost, colors.primaryEdge()));
            render(scheme, new VBox(borders.keySet().toArray(Node[]::new)));

            borders.forEach((button, color) -> {
                state(button, "focus-visible");
                List<BorderStroke> strokes = button.getBorder().getStrokes();
                assertEquals(2, strokes.size(), button::toString);
                assertEquals(color, strokes.getFirst().getTopStroke(), button::toString);
                assertEquals(new BorderWidths(1), strokes.getFirst().getWidths(), button::toString);
                assertEquals(Insets.EMPTY, strokes.getFirst().getInsets(), button::toString);
                assertRing(button, new CornerRadii(corner(RING_RADIUS)));
            });
        });
    }

    /// Focused as an editing cell focuses its check box with `requestFocus()`, with the ring of the selected row.
    @DisplayName("A focused check box in a cell has the focus ring, within the cell")
    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void testFocusedCheckBoxInACellHasTheRing(boolean treeTable) {
        runOnFxThread(() -> {
            Control view = treeTable ? checkBoxTreeTable(false, "Root") : checkBoxTable(false, "Item");
            render(ColorScheme.LIGHT, new StackPane(view));
            String cellClass = treeTable ? ".check-box-tree-table-cell" : ".check-box-table-cell";
            Region cell = region(view, cellClass);
            Region checkBox = region(cell, ".check-box");
            Region box = region(checkBox, ".box");
            state(checkBox, "focused", "focus-visible");

            assertRing(box, Colors.of(ColorScheme.LIGHT).mutedForeground(),
                    new CornerRadii(corner(((CheckBox) checkBox).getFont(), CHECK_BOX_RADIUS + RING_WIDTH)));
            Bounds ring = cell.sceneToLocal(box.localToScene(box.getLayoutBounds()));
            assertTrue(ring.getMinY() - RING_WIDTH >= 0 && ring.getMaxY() + RING_WIDTH <= cell.getHeight(),
                    () -> ring + " in " + cell.getHeight());
        });
    }

    @DisplayName("A focused pagination shows the focus ring on the selected page")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testFocusedPaginationShowsTheFocusRing(Corners corners) {
        runOnFxThread(() -> {
            Pagination numbers = new Pagination(10);
            Pagination bullets = styled(new Pagination(10), Pagination.STYLE_CLASS_BULLET);
            render(ColorScheme.DARK, new VBox(numbers, bullets),
                    Theme.of(Palette.of()).withCorners(corners).stylesheets());
            Region page = region(numbers, ".number-button:selected");
            double radius = corners == Corners.ROUNDED ? corner(((Labeled) page).getFont(), RING_RADIUS) : 0;
            Region bullet = region(bullets, ".bullet-button:selected");
            double width = page.prefWidth(-1);

            state(numbers, "focus-visible");
            state(bullets, "focus-visible");

            assertRing(page, new CornerRadii(radius));
            assertEquals(width, page.prefWidth(-1), EPS);
            assertEquals(-1, page.getViewOrder());
            assertEquals(List.of(Color.TRANSPARENT, Colors.DARK.ring(), Colors.DARK.background(),
                    Colors.DARK.primaryEdge(), Colors.DARK.primary()), fills(bullet));
            assertEquals(List.of(Insets.EMPTY, new Insets(2), new Insets(4), new Insets(6), new Insets(7)),
                    insets(bullet));
            assertEquals(BorderWidths.EMPTY, bullet.getBorder().getStrokes().getFirst().getWidths());
        });
    }

    /// Clicking outside does not move the focus, so a focus border would stay.
    @DisplayName("A list, tree, table, scroll or split pane keeps its border when focused")
    @ParameterizedTest
    @MethodSource("framedControls")
    void testFramedControlsKeepTheirBorderWhenFocused(Supplier<Control> control) {
        runOnFxThread(() -> {
            Control view = control.get();
            render(ColorScheme.LIGHT, new StackPane(view));
            Background background = view.getBackground();
            Border border = view.getBorder();

            state(view, "focused", "focus-within");

            assertEquals(background, view.getBackground());
            assertEquals(border, view.getBorder());
        });
    }

    @DisplayName("Views in split and titled panes, scroll and split panes in tabs, edge to edge only show the focus")
    @Test
    void testFramelessViewsOnlyShowTheKeyboardFocus() {
        runOnFxThread(() -> {
            ListView<String> inSplitPane = new ListView<>();
            ScrollPane scrollPaneInSplitPane = new ScrollPane();
            ListView<String> inTitledPane = new ListView<>();
            SplitPane splitPaneInTitledPane = new SplitPane(new Label("Left"), new Label("Right"));
            ScrollPane edgeToEdge = styled(new ScrollPane(), "edge-to-edge");
            ScrollPane scrollPaneInTab = new ScrollPane();
            SplitPane splitPaneInTab = new SplitPane(new Label("Left"), new Label("Right"));
            render(ColorScheme.LIGHT, new VBox(new SplitPane(inSplitPane, scrollPaneInSplitPane),
                    new TitledPane("Title", inTitledPane), new TitledPane("Title", splitPaneInTitledPane),
                    edgeToEdge, new TabPane(new Tab("Scroll", scrollPaneInTab), new Tab("Split", splitPaneInTab))));

            for (Region region : List.<Region>of(inSplitPane, scrollPaneInSplitPane, inTitledPane,
                    splitPaneInTitledPane, edgeToEdge, scrollPaneInTab, splitPaneInTab)) {
                state(region, "focused");
                assertEquals(List.of(Insets.EMPTY, Insets.EMPTY), insets(region));
                state(region, "focus-visible");
                assertEquals(List.of(Insets.EMPTY, new Insets(2)), insets(region));
                assertEquals(Colors.LIGHT.ring(), fills(region).getFirst());
            }
        });
    }

    /// The cells or the content cover all but its outer line and show the focus themselves, an empty control shows
    /// the ring.
    @DisplayName("A keyboard focused list, tree, table, scroll or split pane has a 2px ring inside, also in a tab")
    @ParameterizedTest
    @MethodSource("framedControls")
    void testKeyboardFocusOfFramedControlsIsARingInside(Supplier<Control> control) {
        runOnFxThread(() -> {
            Control view = control.get();
            Control inTab = control.get();
            render(ColorScheme.DARK, new VBox(view, new TabPane(new Tab("Tab", inTab))));

            for (Control focused : List.of(view, inTab)) {
                state(focused, "focused", "focus-visible");
                assertEquals(List.of(Colors.DARK.ring(), Colors.DARK.background()), fills(focused),
                        focused::toString);
                assertEquals(List.of(Insets.EMPTY, new Insets(2)), insets(focused), focused::toString);
            }
        });
    }

    @DisplayName("A control focused by the mouse has no focus ring")
    @ParameterizedTest
    @MethodSource("mouseFocusControls")
    void testMouseFocusHasNoRing(Supplier<Region> control, String selector) {
        runOnFxThread(() -> {
            Region region = control.get();
            render(ColorScheme.LIGHT, new StackPane(region));
            Region part = partOf(region, selector);
            Border unfocused = part.getBorder();
            state(region, "focused");

            assertEquals(unfocused, part.getBorder());
        });
    }

    /// A pill after the first keeps the border without its left side.
    @DisplayName("The focus ring of the pill buttons and toggle buttons of Modena follows the outer corners")
    @ParameterizedTest
    @CsvSource({ "ROUNDED, false", "ROUNDED, true", "SHARP, false", "SHARP, true" })
    void testPillFocusRingFollowsTheOuterCorners(Corners corners, boolean toggle) {
        runOnFxThread(() -> {
            double radius = corners == Corners.ROUNDED ? corner(RING_RADIUS) : 0;
            List<ButtonBase> pills = Stream.of("left-pill", "center-pill", "right-pill")
                    .map(pill -> styled(toggle ? new ToggleButton(pill) : new Button(pill), pill))
                    .toList();
            render(ColorScheme.LIGHT, new HBox(pills.toArray(Node[]::new)),
                    Theme.of(Palette.of()).withCorners(corners).stylesheets());

            for (Node node : pills) {
                state(node, "focus-visible");
            }

            assertRing(pills.get(0), new CornerRadii(radius, 0, 0, radius, false));
            assertRing(pills.get(1), CornerRadii.EMPTY);
            assertRing(pills.get(2), new CornerRadii(0, radius, radius, 0, false));
            for (ButtonBase pill : pills.subList(1, 3)) {
                assertEquals(new BorderWidths(1, 1, 1, 0), pill.getBorder().getStrokes().getFirst().getWidths());
            }
        });
    }

    @DisplayName("The focus ring of a radio button is round with any corners")
    @ParameterizedTest
    @EnumSource(Corners.class)
    void testRadioButtonFocusRingIsRound(Corners corners) {
        runOnFxThread(() -> assertSecondBorder(ColorScheme.LIGHT, corners, new RadioButton("Radio"), ".radio",
                "focus-visible", new CornerRadii(em())));
    }

    @DisplayName("A gap separates the focus ring of the slider thumb from the track")
    @Test
    void testSliderFocusRingHasAGap() {
        runOnFxThread(() -> {
            Slider slider = new Slider();
            render(ColorScheme.DARK, new StackPane(slider));
            Region thumb = region(slider, ".thumb");
            Insets insets = thumb.getInsets();
            state(slider, "focus-visible");

            // A 3 px ring and a 2 px gap around the 16 px thumb, which starts 4 px inside its 24 px target
            assertEquals(List.of(Color.TRANSPARENT, Colors.DARK.ring(), Colors.DARK.background(),
                    Colors.DARK.primaryEdge(), Colors.DARK.primary()), fills(thumb));
            assertEquals(List.of(Insets.EMPTY, new Insets(-1), new Insets(2), new Insets(4), new Insets(5)),
                    insets(thumb));
            // The ring does not grow the thumb
            assertEquals(insets, thumb.getInsets());
        });
    }

    /// Instead of the dashed focus indicator of Modena.
    @DisplayName("The focus ring of a tab is 2px, also on the bar of a floating tab pane")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTabFocusRingIsAlsoOnTheBar(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TabPane tabPane = new TabPane(new Tab("Tab"));
            TabPane floating = styled(new TabPane(new Tab("Tab")), TabPane.STYLE_CLASS_FLOATING);
            render(scheme, new VBox(tabPane, floating));
            Region tab = region(tabPane, ".tab");
            BorderStroke stroke = tab.getBorder().getStrokes().getFirst();
            assertEquals(new BorderWidths(2), stroke.getWidths());
            assertEquals(Color.TRANSPARENT, stroke.getTopStroke());

            for (TabPane pane : List.of(tabPane, floating)) {
                state(pane, "focused", "focus-visible");
                assertEquals(colors.ring(), border(region(pane, ".tab")));
                assertEquals(Color.TRANSPARENT, border(region(pane, ".focus-indicator")));
            }
        });
    }

    @DisplayName("The focus ring of a titled pane does not move the title and is drawn over the content")
    @Test
    void testTitledPaneFocusRingDoesNotMoveTheTitle() {
        runOnFxThread(() -> {
            TitledPane titledPane = new TitledPane("Title", new Label("Content"));
            render(ColorScheme.LIGHT, titledPane);
            Region title = region(titledPane, ".title");
            Insets insets = title.getInsets();

            state(titledPane, "focused", "focus-visible");

            assertEquals(insets, title.getInsets());
            assertEquals(-1, title.getViewOrder());
        });
    }

    private static void assertRing(Region region, CornerRadii radii) {
        assertRing(region, Colors.of(region.getScene().getPreferences().getColorScheme()).ring(), radii);
    }

    /// Asserts the 3 px ring as the last border, outside the bounds, visible on the background.
    private static void assertRing(Region region, Color color, CornerRadii radii) {
        BorderStroke ring = region.getBorder().getStrokes().getLast();

        assertEquals(color, ring.getTopStroke());
        assertEquals(BorderStrokeStyle.SOLID, ring.getTopStyle());
        assertEquals(new BorderWidths(RING_WIDTH), ring.getWidths());
        assertEquals(new Insets(-RING_WIDTH), ring.getInsets());
        assertEquals(radii, ring.getRadii());
    }

    /// Asserts the ring of the control with the focus pseudo-class, on the part with the selector if there is one.
    private static void assertSecondBorder(ColorScheme scheme, Corners corners, Region control, String selector,
                                           String focus, CornerRadii radii) {
        render(scheme, new StackPane(control), Theme.of(Palette.of()).withCorners(corners).stylesheets());
        Region region = partOf(control, selector);
        double width = control.prefWidth(-1);
        Background background = region.getBackground();

        state(control, "focused", focus);

        assertEquals(2, region.getBorder().getStrokes().size());
        assertRing(region, radii);
        // Without the focus backgrounds of Modena
        assertEquals(background, region.getBackground());
        assertEquals(width, control.prefWidth(-1), EPS);
        // Drawn over the controls after it
        assertEquals(-1, control.getViewOrder());
    }

    private static Stream<Arguments> borderlessControls() {
        return Stream.of(
                argumentSet("Split menu button", (Supplier<Region>) SplitMenuButton::new, null),
                argumentSet("Tool bar overflow button", (Supplier<Region>) ThemedBaseTest::overflowToolBar,
                        ".tool-bar-overflow-button"));
    }

    private static Stream<Arguments> framedControls() {
        return Stream.<Supplier<Control>>of(ListView::new, TreeView::new, TableView::new, TreeTableView::new,
                ScrollPane::new, SplitPane::new).map(Arguments::of);
    }

    private static Stream<Arguments> mouseFocusControls() {
        return rings()
                .filter(ring -> ring.focus().equals("focus-visible"))
                .map(ring -> argumentSet(ring.name(), ring.control(), ring.selector()));
    }

    private static Stream<Arguments> ringControlsWithSchemes() {
        return withSchemes(rings().map(ring -> argumentSet(ring.name(), ring.control(), ring.selector(), ring.focus(),
                ring.radii())));
    }

    private static Stream<Ring> rings() {
        return Stream.of(
                new Ring("Button", () -> new Button("Button"), "focus-visible"),
                new Ring("Toggle button", () -> new ToggleButton("Toggle"), "focus-visible"),
                new Ring("Menu button", () -> new MenuButton("Menu"), "focus-visible"),
                new Ring("Hyperlink", () -> new Hyperlink("Hyperlink"), "focus-visible"),
                new Ring("Text field", TextField::new, "focused"),
                new Ring("Password field", PasswordField::new, "focused"),
                new Ring("Text area", TextArea::new, "focused"),
                new Ring("Combo box", ComboBox<String>::new, "focus-visible"),
                new Ring("Editable combo box", ThemedBaseTest::editableComboBox, "focused"),
                new Ring("Choice box", ChoiceBox<String>::new, "focus-visible"),
                new Ring("Color picker", ColorPicker::new, "focus-visible"),
                new Ring("Date picker", DatePicker::new, "focused"),
                new Ring("Non-editable date picker", () -> {
                    DatePicker datePicker = new DatePicker();
                    datePicker.setEditable(false);
                    return datePicker;
                }, "focus-visible"),
                new Ring("Spinner", Spinner<Integer>::new, "contains-focus"),
                new Ring("Check box", () -> new CheckBox("Check"), ".box", "focus-visible",
                        new CornerRadii(corner(CHECK_BOX_RADIUS + RING_WIDTH))),
                new Ring("Titled pane", () -> new TitledPane("Title", new Label("Content")),
                        ".title", "focus-visible",
                        new CornerRadii(corner(RING_RADIUS), corner(RING_RADIUS), 0, 0, false)),
                new Ring("Collapsed titled pane", ThemedBaseTest::collapsedTitledPane, ".title",
                        "focus-visible", new CornerRadii(corner(RING_RADIUS))));
    }

    /// A control with a focus ring on itself or on the part of the selector, shown in the focus state.
    private record Ring(String name, Supplier<Region> control, String selector, String focus, CornerRadii radii) {

        Ring(String name, Supplier<Region> control, String focus) {
            this(name, control, null, focus, new CornerRadii(corner(RING_RADIUS)));
        }
    }
}
