package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.styled;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.beans.Observable;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import tools.maran.shadfx.Corners;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Spacing;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.Theme;

/// Manual test application for the [Theme].
///
/// @author Marius Hanl
public class SamplerApp extends Application {

    private final ObjectProperty<Preset> preset = new SimpleObjectProperty<>(Preset.DEFAULT);
    /// `null` for Modena.
    private final ObjectProperty<Palette> palette = new SimpleObjectProperty<>(Preset.DEFAULT.palette());
    private final BooleanBinding modena = palette.isNull();
    private final ObjectProperty<Corners> corners = new SimpleObjectProperty<>(Corners.ROUNDED);
    private final ObjectProperty<Spacing> spacing = new SimpleObjectProperty<>(Spacing.DEFAULT);
    /// `null` for the one of the OS.
    private final ObjectProperty<ColorScheme> scheme = new SimpleObjectProperty<>();
    /// The em sizes of the theme follow the font size of the root.
    private final Spinner<Integer> fontSize = new Spinner<>(8, 32, (int) Math.round(Font.getDefault().getSize()));
    private final CheckBox platformFontSize = new CheckBox("Platform");
    private final CheckBox effects = new CheckBox("Effects");
    private final CheckBox utilities = new CheckBox("Utilities");
    private Stage colorWindow;
    private final List<ColorOption> colorOptions = List.of(
            new ColorOption("Primary", new ColorPicker(), Palette::lightPrimary, Palette::darkPrimary,
                    Palette::withPrimary),
            new ColorOption("Background", new ColorPicker(), Palette::lightBackground, Palette::darkBackground,
                    Palette::withBackground),
            new ColorOption("Foreground", new ColorPicker(), Palette::lightForeground, Palette::darkForeground,
                    Palette::withForeground),
            new ColorOption("Destructive", new ColorPicker(), Palette::lightDestructive, Palette::darkDestructive,
                    Palette::withDestructive));
    /// Shows the failure of [Palette#checked()], the theme still applies the colors.
    private final Label wcag = styled(new Label(), "wcag-warning");

    public static void main() {
        launch();
    }

    @Override
    public void start(Stage stage) {
        List<LazyTab> libraries = List.of(
                new LazyTab("SvgNode", LibrarySampler.svgNodes(), Option.MULTIPLE_SELECTION,
                        Option.FIXED_CELL_SIZE),
                new LazyTab("Extended table", LibrarySampler.extendedTables(), Option.MULTIPLE_SELECTION,
                        Option.CELL_SELECTION, Option.FIXED_CELL_SIZE, Option.HIGHLIGHT_FIXED,
                        Option.HIGHLIGHT_EDITABLE, Option.HIGHLIGHT_INVALID, Option.HIGHLIGHT_EDITING));
        TabPane libraryPane = tabPane(libraries);
        LazyTab libraryTab = new LazyTab("External libraries", libraryPane);
        List<LazyTab> tabs = List.of(new LazyTab("Examples", ExampleSampler.view(), Option.MULTIPLE_SELECTION,
                        Option.FIXED_CELL_SIZE),
                new LazyTab("Controls", ControlSampler.view()),
                new LazyTab("Containers", ContainerSampler.view(), Option.MULTIPLE_SELECTION, Option.CELL_SELECTION,
                        Option.FIXED_CELL_SIZE),
                new LazyTab("Editors", EditorSampler.view(), Option.FIXED_CELL_SIZE),
                new LazyTab("Virtualized", VirtualizedSampler.view(), Option.MULTIPLE_SELECTION,
                        Option.CELL_SELECTION, Option.FIXED_CELL_SIZE),
                new LazyTab("Charts", ChartSampler.view()),
                new LazyTab("Variants", VariantSampler.view(), Option.MULTIPLE_SELECTION, Option.CELL_SELECTION,
                        Option.FIXED_CELL_SIZE),
                new LazyTab("Typography and spacing", TypographySpacingSampler.view()), libraryTab);
        TabPane tabPane = tabPane(tabs);
        ObservableValue<LazyTab> shownTab = selectedTab(tabPane)
                .flatMap(tab -> tab == libraryTab ? selectedTab(libraryPane) : new SimpleObjectProperty<>(tab));

        shownTab.addListener((_, old, tab) -> {
            old.saveOptions();
            tab.restoreOptions();
        });

        MenuButton presets = presets();
        // A window, as the custom color dialog of a color picker in a popup does not open
        Button colors = new Button();
        colors.setOnAction(_ -> showColors(stage));
        HBox schemes = segmented(scheme, Arrays.asList(null, ColorScheme.LIGHT, ColorScheme.DARK));
        ToolBar toolBar = new ToolBar(label("Palette", presets), presets, label("Scheme", schemes), schemes, colors,
                menu("Theme settings", themeForm()));
        wcag.setWrapText(true);
        wcag.setMaxWidth(Double.MAX_VALUE);
        wcag.managedProperty().bind(wcag.textProperty().isNotNull());
        wcag.visibleProperty().bind(wcag.managedProperty());

        // Over the empty end of the tab header, but before the tabs in the focus order
        MenuButton tabMenu = tabMenu(shownTab);
        tabMenu.setViewOrder(-1);
        StackPane.setAlignment(tabMenu, Pos.TOP_RIGHT);
        StackPane.setMargin(tabMenu, new Insets(4));
        StackPane content = new StackPane(tabMenu, tabPane);

        Scene scene = new Scene(new BorderPane(content, new VBox(toolBar, wcag), null, null, null), 1200, 800);
        followScheme();
        bindColors(scene.getPreferences().colorSchemeProperty(), colors);
        bindTheme(scene);

        stage.setTitle("ShadFX Sampler");
        stage.setScene(scene);
        stage.show();
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        Stream.concat(tabs.stream(), libraries.stream()).forEach(LazyTab::detachWhileHidden);
    }

    private static void addOption(GridPane form, String name, Node control) {
        form.addRow(form.getRowCount(), label(name, control), control);
    }

    /// Applies the theme, or Modena, to the scene and the open dialogs.
    private void applyTheme(Scene scene) {
        wcag.setText(null);
        List<String> stylesheets = new ArrayList<>();
        if (palette.get() == null) {
            stylesheets.addAll(platformFontSize.isSelected() ? List.of(Sampler.MODENA_STYLESHEET, Sampler.STYLESHEET)
                    : List.of(Sampler.MODENA_STYLESHEET,
                            stylesheet(".root { -fx-font-size: " + fontSize.getValue() + "px; }"),
                            Sampler.STYLESHEET));
        } else {
            try {
                palette.get().checked();
            } catch (IllegalArgumentException e) {
                wcag.setText("Below WCAG AA: " + e.getMessage());
            }
            Theme theme = Theme.of(palette.get()).withCorners(corners.get()).withSpacing(spacing.get())
                    .withEffects(effects.isSelected()).withUtilities(utilities.isSelected());
            if (!platformFontSize.isSelected()) {
                theme = theme.withFontSize(fontSize.getValue());
            }
            stylesheets.addAll(theme.stylesheets(Sampler.STYLESHEET));
        }
        if (Option.FIXED_CELL_SIZE.activeProperty().get()) {
            stylesheets.add(Sampler.FIXED_CELL_SIZE_STYLESHEET);
        }
        scene.getStylesheets().setAll(stylesheets);
        // Windows without an owner, or that copied the stylesheets once, e.g. the custom color dialog
        Window.getWindows().stream().filter(window -> !(window instanceof PopupWindow) && window.getScene() != scene)
                .forEach(window -> window.getScene().getStylesheets().setAll(stylesheets));
    }

    /// The pickers show and edit the colors of the shown color scheme, also the one of the OS, which the menu names.
    private void bindColors(ObjectProperty<ColorScheme> shownScheme, Button colors) {
        colors.textProperty().bind(shownScheme.map(
                shown -> shown == ColorScheme.DARK ? "Change dark colors" : "Change light colors"));
        colors.disableProperty().bind(modena);
        Runnable showSchemeColors = () -> {
            if (palette.get() != null) {
                colorOptions.forEach(option -> option.show(palette.get(), shownScheme.get()));
            }
        };
        showSchemeColors.run();

        // An edited color is no longer the preset. The palette is opaque, the custom color dialog has an opacity.
        colorOptions.forEach(option -> option.picker.valueProperty().addListener((_, _, color) -> {
            Palette edited = option.edit(palette.get(), shownScheme.get(),
                    Color.color(color.getRed(), color.getGreen(), color.getBlue()));
            if (edited != palette.get()) {
                preset.set(null);
                palette.set(edited);
            }
        }));
        shownScheme.addListener(_ -> showSchemeColors.run());
        palette.addListener(_ -> showSchemeColors.run());
        preset.addListener((_, _, value) -> {
            if (value != null) {
                palette.set(value.palette());
            }
        });
        Platform.getPreferences().addListener((InvalidationListener) _ -> {
            if (preset.get() == Preset.PREFERENCES) {
                palette.set(Preset.PREFERENCES.palette());
            }
        });
    }

    private void bindTheme(Scene scene) {
        applyTheme(scene);
        Stream.<Observable>of(palette, corners, spacing, fontSize.valueProperty(), platformFontSize.selectedProperty(),
                        utilities.selectedProperty(), effects.selectedProperty(),
                        Option.FIXED_CELL_SIZE.activeProperty())
                .forEach(property -> property.addListener(_ -> applyTheme(scene)));
    }

    private GridPane colorForm() {
        GridPane form = form();
        colorOptions.forEach(option -> addOption(form, option.name, option.picker));
        return form;
    }

    /// Every window follows the chosen color scheme, JavaFX only applies it to popups.
    private void followScheme() {
        Window.getWindows().addListener((ListChangeListener<Window>) change -> {
            while (change.next()) {
                change.getAddedSubList()
                        .forEach(window -> window.getScene().getPreferences().setColorScheme(scheme.get()));
            }
        });
        scheme.addListener(_ -> Window.getWindows()
                .forEach(window -> window.getScene().getPreferences().setColorScheme(scheme.get())));
    }

    private static GridPane form() {
        return styled(new GridPane(), "form");
    }

    private static Label label(String name, Node control) {
        Label label = new Label(name);
        label.setLabelFor(control);
        return label;
    }

    /// A menu button with the content, which stays open while the content is used.
    private static MenuButton menu(String name, Node content) {
        return new MenuButton(name, null, new CustomMenuItem(content, false));
    }

    /// The presets, of which an edited palette is none.
    private MenuButton presets() {
        MenuButton presets = new MenuButton();
        presets.textProperty().bind(preset.map(Preset::toString).orElse("Custom"));
        ToggleGroup group = new ToggleGroup();
        for (Preset value : Preset.values()) {
            if (value == Preset.MODENA) {
                presets.getItems().add(new SeparatorMenuItem());
            }
            RadioMenuItem item = new RadioMenuItem(value.toString());
            item.setToggleGroup(group);
            item.setOnAction(_ -> preset.set(value));
            preset.subscribe(selected -> item.setSelected(selected == value));
            presets.getItems().add(item);
        }
        return presets;
    }

    private static Node tabForm(ObservableValue<LazyTab> shownTab) {
        VBox form = styled(new VBox(), "form");
        for (Option option : Option.values()) {
            CheckBox checkBox = new CheckBox(option.toString());
            checkBox.selectedProperty().bindBidirectional(option.activeProperty());
            checkBox.visibleProperty().bind(shownTab.map(
                    tab -> option == Option.DISABLED || tab.options().contains(option)));
            checkBox.managedProperty().bind(checkBox.visibleProperty());
            form.getChildren().add(checkBox);
        }
        return form;
    }

    /// A button group with one toggle per value, synced with the property and never without a selection. A `null`
    /// value is the one of the system.
    private static <T extends Enum<T>> HBox segmented(ObjectProperty<T> property, List<T> values) {
        ToggleGroup group = new ToggleGroup();
        HBox buttons = styled(new HBox(), Styles.BUTTON_GROUP);
        for (T value : values) {
            ToggleButton button = new ToggleButton(value == null ? "System" : Samples.name(value));
            button.setToggleGroup(group);
            buttons.getChildren().add(button);
        }
        Runnable select = () -> group.selectToggle(group.getToggles().get(values.indexOf(property.get())));
        select.run();
        property.addListener(_ -> select.run());
        group.selectedToggleProperty().addListener((_, old, toggle) -> {
            if (toggle == null) {
                group.selectToggle(old);
            } else {
                property.set(values.get(group.getToggles().indexOf(toggle)));
            }
        });
        return buttons;
    }

    /// Counts the options of the shown tab, with [Option#DISABLED] of every tab.
    private static MenuButton tabMenu(ObservableValue<LazyTab> shownTab) {
        MenuButton menu = menu(null, tabForm(shownTab));
        menu.textProperty().bind(shownTab.map(tab -> "Tab settings (" + (tab.options().size() + 1) + ")"));
        return menu;
    }

    private static ObservableValue<LazyTab> selectedTab(TabPane tabPane) {
        return tabPane.getSelectionModel().selectedItemProperty().map(LazyTab.class::cast);
    }

    /// Shows the color pickers in a window of the stage with its stylesheets, it follows the color scheme as well.
    private void showColors(Stage owner) {
        if (colorWindow == null) {
            Scene scene = new Scene(colorForm());
            scene.getRoot().disableProperty().bind(modena);
            scene.getStylesheets().setAll(owner.getScene().getStylesheets());
            colorWindow = new Stage(StageStyle.UTILITY);
            colorWindow.initOwner(owner);
            colorWindow.setTitle("Colors");
            colorWindow.setScene(scene);
        }
        colorWindow.show();
        colorWindow.toFront();
    }

    private static String stylesheet(String css) {
        return "data:text/css;base64," + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
    }

    private static TabPane tabPane(List<LazyTab> tabs) {
        TabPane tabPane = new TabPane(tabs.toArray(Tab[]::new));
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabPane;
    }

    /// The settings of the theme, of which only the font size applies to Modena.
    private GridPane themeForm() {
        fontSize.setEditable(true);
        fontSize.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(fontSize, Priority.ALWAYS);
        platformFontSize.setSelected(true);
        fontSize.disableProperty().bind(platformFontSize.selectedProperty());
        effects.setSelected(true);
        utilities.setSelected(true);

        Node cornerGroup = segmented(corners, List.of(Corners.values()));
        Node spacingGroup = segmented(spacing, List.of(Spacing.values()));
        Stream.of(cornerGroup, effects, utilities).forEach(node -> node.disableProperty().bind(modena));
        // The spacing only scales the utility classes
        spacingGroup.disableProperty().bind(modena.or(utilities.selectedProperty().not()));

        GridPane form = form();
        addOption(form, "Corners", cornerGroup);
        addOption(form, "Spacing", spacingGroup);
        addOption(form, "Font size", styled(new HBox(fontSize, platformFontSize), "option"));
        form.addColumn(1, effects, utilities);
        return form;
    }

    /// A picker of one palette color, which edits the color of the shown color scheme.
    private record ColorOption(String name, ColorPicker picker, Function<Palette, Color> light,
                               Function<Palette, Color> dark, PaletteEdit with) {

        /// The same palette where the color is unchanged, so that showing the colors keeps the default palette.
        Palette edit(Palette palette, ColorScheme scheme, Color color) {
            boolean isDark = scheme == ColorScheme.DARK;
            if (color.equals(isDark ? dark.apply(palette) : light.apply(palette))) {
                return palette;
            }
            return isDark ? with.apply(palette, light.apply(palette), color)
                    : with.apply(palette, color, dark.apply(palette));
        }

        void show(Palette palette, ColorScheme scheme) {
            picker.setValue(scheme == ColorScheme.DARK ? dark.apply(palette) : light.apply(palette));
        }
    }

    private interface PaletteEdit {

        Palette apply(Palette palette, Color light, Color dark);
    }
}
