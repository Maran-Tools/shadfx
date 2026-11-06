package tools.maran.shadfx.specs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.params.provider.Arguments.argumentSet;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Palette;
import tools.maran.shadfx.Theme;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless tests of the popups: frame, shadow and color scheme.
///
/// @author Marius Hanl
class PopupTest extends ThemedBaseTest {

    @DisplayName("Popups are flat with the background, not the one of the control's parent, and a border")
    @ParameterizedTest
    @MethodSource("popupControlsWithSchemes")
    void testPopupIsFlatWithABorder(Supplier<Control> control, String selector, ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Control owner = control.get();
            Stage stage = stage(scheme, inverse(), styled(new StackPane(owner), "inverse"));
            Region content = region(showPopup(stage, owner), selector);

            assertEquals(List.of(colors.background()), fills(content));
            assertEquals(colors.border(), border(content));
        });
    }

    @DisplayName("Popups have the shadow of the theme")
    @ParameterizedTest
    @MethodSource("popupControls")
    void testPopupHasTheShadowOfTheTheme(Supplier<Control> control, String selector) {
        runOnFxThread(() -> {
            DropShadow shadow = (DropShadow) region(showPopup(ColorScheme.LIGHT, control.get()), selector).getEffect();

            assertEquals(Color.web("#0000001a"), shadow.getColor());
            assertEquals(6, shadow.getRadius());
            assertEquals(4, shadow.getOffsetY());
        });
    }

    @DisplayName("Popups have no shadow without the effects")
    @ParameterizedTest
    @MethodSource("popupControls")
    void testPopupHasNoShadowWithoutTheEffects(Supplier<Control> control, String selector) {
        runOnFxThread(() -> {
            Parent popup = showPopup(ColorScheme.LIGHT, control.get(),
                    Theme.of(Palette.of()).withEffects(false).stylesheets());

            assertNull(region(popup, selector).getEffect());
        });
    }

    /// The theme colors are looked-up colors of `.root`, which a popup control inherits from its owner, but a dialog
    /// is a stage of its own and resolves them with the color scheme of its own scene.
    @DisplayName("A popup follows the color scheme of its owner, a dialog keeps the one of the OS")
    @Test
    void testPopupFollowsItsOwnerAndDialogKeepsTheOsColorScheme() {
        runOnFxThread(() -> {
            ColorScheme os = Platform.getPreferences().getColorScheme();
            ColorScheme other = os == ColorScheme.DARK ? ColorScheme.LIGHT : ColorScheme.DARK;
            Stage stage = stage(other);
            new ContextMenu(new MenuItem("Item")).show(stage);
            Region menu = region(popupRoot(stage), ".context-menu > .context-menu");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.initOwner(stage);
            alert.getDialogPane().getStylesheets().setAll(Theme.of(Palette.of()).stylesheets());
            alert.show();
            alert.getDialogPane().applyCss();

            assertEquals(Colors.of(other).background(), fill(menu));
            assertEquals(Colors.of(os).background(), fill(alert.getDialogPane()));
        });
    }

    private static Stream<Arguments> popupControlsWithSchemes() {
        return withSchemes(popupControls());
    }

    private static Stream<Arguments> popupControls() {
        return Stream.of(
                argumentSet("Combo box", (Supplier<Control>) () -> new ComboBox<>(
                        FXCollections.observableArrayList("Item")), ".list-view"),
                argumentSet("Menu button", (Supplier<Control>) () -> new MenuButton("Menu", null,
                        new MenuItem("Item")), ".context-menu > .context-menu"),
                argumentSet("Choice box", (Supplier<Control>) () -> new ChoiceBox<>(
                        FXCollections.observableArrayList("Item")), ".context-menu > .context-menu"),
                argumentSet("Color picker", (Supplier<Control>) ColorPicker::new, ".color-palette"),
                argumentSet("Date picker", (Supplier<Control>) DatePicker::new, ".date-picker-popup"));
    }
}
