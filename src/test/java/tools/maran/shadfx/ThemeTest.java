package tools.maran.shadfx;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.UnaryOperator;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.css.CssParser;
import javafx.css.Stylesheet;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.Pagination;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/// Headless tests for the [Theme] and its stylesheets.
///
/// @author Marius Hanl
class ThemeTest extends ThemedBaseTest {

    /// In a locale with a decimal comma, which CSS does not parse.
    @DisplayName("The font size is set on the root, first, so no stylesheet of the theme overrides it")
    @Test
    void testFontSizeIsSetOnTheRoot() {
        Locale locale = Locale.getDefault();
        Locale.setDefault(Locale.GERMANY);
        try {
            runOnFxThread(() -> {
                for (Corners corners : Corners.values()) {
                    Label label = new Label("Label");
                    List<String> stylesheets = Theme.of(Palette.of()).withCorners(corners).withFontSize(17.5)
                            .stylesheets();
                    render(ColorScheme.LIGHT, new StackPane(label), stylesheets);

                    assertEquals(17.5, label.getFont().getSize(), EPS);
                    assertEquals(Theme.dataUrl(".root { -fx-font-size: 17.5px; }"), stylesheets.getFirst());
                }
            });
        } finally {
            Locale.setDefault(locale);
        }
    }

    @DisplayName("The font size must be 1 to 100 px")
    @Test
    void testFontSizeIsValidated() {
        for (double invalid : List.of(0.0, 101.0, Double.NaN)) {
            assertThrows(IllegalArgumentException.class, () -> Theme.of(Palette.of()).withFontSize(invalid));
        }
        for (double valid : List.of(1.0, 100.0)) {
            assertDoesNotThrow(() -> Theme.of(Palette.of()).withFontSize(valid));
        }
    }

    /// A misspelled looked-up color is only logged when a rule using it is applied, and Modena's color stays. Catches
    /// misspellings only: a color defined in any rule counts as defined for every rule.
    @DisplayName("Every looked-up color is defined by the theme, the palette or the root of Modena")
    @Test
    void testLookedUpColorsAreDefined() {
        Theme theme = Theme.of(Palette.of()).withCorners(Corners.SHARP);
        List<String> stylesheets = new ArrayList<>(theme.stylesheets());
        stylesheets.addAll(Theme.of(Palette.of()).stylesheets());
        Set<String> defined = Css.rootProperties(Css.modena());
        Set<String> used = new TreeSet<>();
        for (Stylesheet stylesheet : stylesheets.stream().distinct().map(Css::load).toList()) {
            defined.addAll(Css.properties(stylesheet));
            used.addAll(Css.lookups(stylesheet));
        }

        used.removeAll(defined);
        assertEquals(Set.of(), used);
    }

    /// A looked-up color defined in a scope, e.g. `-color-class` or `-chart`, is only reported when a rule outside of
    /// it uses the color, and Modena's color stays.
    @DisplayName("Every looked-up color resolves where it is used in the controls, the classes and the charts")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testLookedUpColorsResolve(ColorScheme scheme) throws IllegalAccessException {
        List<String> styleClasses = new ArrayList<>();
        for (Field field : Styles.class.getFields()) {
            styleClasses.add((String) field.get(null));
        }
        runOnFxThread(() -> {
            CssParser.errorsProperty().clear();
            VBox root = new VBox();
            for (String styleClass : styleClasses) {
                root.getChildren().addAll(styled(new Label(styleClass), styleClass),
                        styled(new Button(styleClass), styleClass), styled(new Text(styleClass), styleClass));
            }
            LineChart<Number, Number> lineChart = new LineChart<>(new NumberAxis(), new NumberAxis());
            BubbleChart<Number, Number> bubbleChart = new BubbleChart<>(new NumberAxis(), new NumberAxis());
            for (XYChart<Number, Number> chart : List.of(lineChart, bubbleChart)) {
                chart.getData().add(new XYChart.Series<>("Series",
                        FXCollections.observableArrayList(new XYChart.Data<>(1, 1, 1))));
            }
            root.getChildren().addAll(lineChart, bubbleChart,
                    new PieChart(FXCollections.observableArrayList(new PieChart.Data("Slice", 1))),
                    defaultButton(), new ToggleButton("Toggle"), new CheckBox("Check"), new RadioButton("Radio"),
                    new Hyperlink("Link"), new TextField(), new TextArea(), new Spinner<Integer>(0, 1, 0),
                    new ChoiceBox<String>(), editableComboBox(), new DatePicker(), new ColorPicker(),
                    new MenuButton("Menu"), new SplitMenuButton(), new MenuBar(new Menu("Menu")), new Slider(),
                    new ProgressBar(0.5), new ProgressIndicator(-1), new Pagination(3), new Separator(),
                    new TitledPane("Titled", new Label("Content")), overflowTabPane(), floatingTabPane(),
                    overflowToolBar(), selectedList("A", "B"), selectFirst(table("A", "B")),
                    selectFirst(treeTable("Root", "A")), cellSelectionTable(), checkBoxTable(false, "A"),
                    new DatePickerSkin(new DatePicker()).getPopupContent());
            render(scheme, root);

            assertEquals(List.of(), CssParser.errorsProperty().stream().map(CssParser.ParseError::getMessage)
                    .toList());
        });
    }

    @DisplayName("A missing palette, corners, spacing or stylesheet is rejected")
    @Test
    void testNullSettingIsRejected() {
        Theme theme = Theme.of(Palette.of());
        assertThrows(NullPointerException.class, () -> Theme.of(null));
        assertThrows(NullPointerException.class, () -> theme.withPalette(null));
        assertThrows(NullPointerException.class, () -> theme.withCorners(null));
        assertThrows(NullPointerException.class, () -> theme.withSpacing(null));
        assertThrows(NullPointerException.class, () -> theme.stylesheets("app.css", null));
    }

    @DisplayName("An own stylesheet after the theme overrides its colors, also the derived ones and per color scheme")
    @Test
    void testOwnStylesheetOverridesTheColors() {
        runOnFxThread(() -> {
            Button button = defaultButton();
            Button hovered = defaultButton();
            TextField textField = new TextField();
            StackPane root = new StackPane(button, hovered, textField);
            String own = Theme.dataUrl(".root { -primary: #ff0000; -primary-hover: #00ff00; -input: #0000ff; } "
                    + "@media (prefers-color-scheme: dark) { .root { -background: #000000; } }");
            List<String> stylesheets = Theme.of(Palette.of(Color.ROYALBLUE)).stylesheets(own);
            render(ColorScheme.DARK, root, stylesheets);
            state(hovered, "hover");

            assertEquals(Color.RED, fill(button));
            assertEquals(Color.LIME, fill(hovered));
            assertEquals(Color.BLUE, border(textField));
            assertEquals(Color.BLACK, fill(root));
        });
    }

    @DisplayName("Sizes in em follow the font size, also the radii")
    @Test
    void testSizesFollowTheFontSize() {
        runOnFxThread(() -> {
            Button button = new Button("Button");
            RadioButton radioButton = new RadioButton("Radio");
            render(ColorScheme.LIGHT, new VBox(button, radioButton),
                    Theme.of(Palette.of()).withFontSize(20).stylesheets());

            assertEquals(new CornerRadii(20), backgroundRadii(region(radioButton, ".radio")));
            assertEquals(new CornerRadii(corner(Font.font(20), RADIUS)), backgroundRadii(button));
        });
    }

    @DisplayName("The stylesheets are in order: theme, palette, corners, effects, style classes, spacing, the own ones")
    @Test
    void testStylesheetsAreInOrder() {
        Palette palette = Palette.of(Color.ROYALBLUE);
        List<String> stylesheets = Theme.of(palette)
                .withCorners(Corners.SHARP)
                .withSpacing(Spacing.COMPACT)
                .stylesheets("app.css", "other.css");

        assertEquals(palette.stylesheet(), stylesheets.get(1));
        assertEquals(Theme.dataUrl(Spacing.COMPACT.css()), stylesheets.get(6));
        assertEquals(List.of("theme.css", "data", "corners/sharp.css", "effects.css", "styles/styles.css",
                "styles/effects.css", "data", "app.css", "other.css"), names(stylesheets));
        Theme theme = Theme.of(palette);
        assertEquals(List.of("theme.css", "data", "corners/rounded.css", "effects.css", "styles/styles.css",
                "styles/rounded.css", "styles/effects.css", "data"), names(theme.stylesheets()));
    }

    /// As the sampler does to switch the theme.
    @DisplayName("Setting other stylesheets on a rendered scene changes the colors, corners and font size")
    @Test
    void testStylesheetsCanBeChangedAtRuntime() {
        runOnFxThread(() -> {
            Button button = defaultButton();
            StackPane root = new StackPane(button);
            render(ColorScheme.LIGHT, root);
            assertEquals(Colors.LIGHT.primary(), fill(button));

            root.getScene().getStylesheets().setAll(Theme.of(Palette.of(Color.ROYALBLUE))
                    .withCorners(Corners.SHARP)
                    .withFontSize(20)
                    .stylesheets());
            root.applyCss();

            assertEquals(Color.ROYALBLUE, fill(button));
            assertEquals(CornerRadii.EMPTY, backgroundRadii(button));
            assertEquals(20, button.getFont().getSize(), EPS);
        });
    }

    @DisplayName("The stylesheets of the style classes and of the effects can be left out")
    @Test
    void testStylesheetsCanBeLeftOut() {
        Theme theme = Theme.of(Palette.of());
        assertEquals(List.of("theme.css", "data", "corners/rounded.css", "effects.css"),
                names(theme.withUtilities(false).withSpacing(Spacing.COMPACT).stylesheets()));
        assertEquals(List.of("theme.css", "data", "corners/rounded.css", "styles/styles.css", "styles/rounded.css",
                "data"), names(theme.withEffects(false).stylesheets()));
    }

    @DisplayName("All stylesheets parse without errors")
    @Test
    void testStylesheetsParseWithoutErrors() {
        CssParser.errorsProperty().clear();

        Theme theme = Theme.of(Palette.of(Color.ROYALBLUE).withDestructive(Color.CRIMSON)).withFontSize(15);
        for (Theme variant : List.of(theme.withSpacing(Spacing.COMPACT), theme,
                theme.withCorners(Corners.SHARP).withSpacing(Spacing.SPACIOUS))) {
            variant.stylesheets().forEach(Css::load);
        }

        assertEquals(List.of(), List.copyOf(CssParser.errorsProperty()));
    }

    @DisplayName("Each with method changes its setting and keeps the other settings of the theme")
    @Test
    void testWithMethodsKeepTheOtherSettings() {
        Palette palette = Palette.of(Color.ROYALBLUE);
        Theme theme = Theme.of(Palette.of());
        Theme custom = theme.withPalette(palette).withCorners(Corners.SHARP).withEffects(false).withFontSize(15)
                .withSpacing(Spacing.COMPACT);
        for (UnaryOperator<Theme> setting : List.<UnaryOperator<Theme>>of(t -> t.withPalette(palette),
                t -> t.withCorners(Corners.SHARP), t -> t.withEffects(false), t -> t.withFontSize(15),
                t -> t.withSpacing(Spacing.COMPACT), t -> t.withUtilities(false))) {
            assertNotEquals(theme.stylesheets(), setting.apply(theme).stylesheets());
        }
        // Setting a value the theme already has keeps all the others, with and without the utilities
        List<UnaryOperator<Theme>> sameSettings = List.of(t -> t.withPalette(palette),
                t -> t.withCorners(Corners.SHARP), t -> t.withEffects(false), t -> t.withFontSize(15),
                t -> t.withSpacing(Spacing.COMPACT));
        for (Theme base : List.of(custom, custom.withUtilities(false))) {
            sameSettings.forEach(same -> assertEquals(base.stylesheets(), same.apply(base).stylesheets()));
        }
        assertEquals(custom.stylesheets(), custom.withUtilities(false).withUtilities(true).stylesheets());
    }

    private static List<String> names(List<String> stylesheets) {
        String base = "/tools/maran/shadfx/";
        return stylesheets.stream()
                .map(url -> url.startsWith("data:") ? "data"
                        : url.contains(base) ? url.substring(url.lastIndexOf(base) + base.length()) : url)
                .toList();
    }
}
