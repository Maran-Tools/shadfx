package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the context menus, the menu items and the menu bar.
///
/// @author Marius Hanl
class MenuTest extends ThemedBaseTest {

    @DisplayName("A context menu is padded with readable items")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testContextMenuIsPaddedWithReadableItems(ColorScheme scheme) {
        runOnFxThread(() -> {
            Region menu = showContextMenu(scheme);
            Labeled label = (Labeled) menu.lookup(".menu-item > .label");

            assertEquals(quarterEm(label.getFont()), menu.getPadding());
            assertReadable(label.getTextFill(), fill(menu));
        });
    }

    @DisplayName("A focused menu item is filled with the primary, its graphic takes the text color (WCAG 1.4.11)")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testFocusedMenuItemIsPrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Region menu = showContextMenu(scheme);
            Region item = region(menu, ".menu-item");
            Region graphic = region(item, ".graphic");

            assertEquals(colors.foreground(), fill(graphic));
            state(item, "focused");
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(item));
            assertEquals(colors.primaryForeground(), fill(graphic));
            assertEquals(List.of(Insets.EMPTY, new Insets(1)), insets(item));
            assertReadable(textFill(item, ".label"), fills(item).getLast());

            // A custom item, e.g. a check box, is not filled
            Region customItem = region(menu, ".custom-menu-item");
            state(customItem, "focused");
            assertNull(customItem.getBackground());
            assertEquals(colors.foreground(), textFill(customItem, ".custom"));
        });
    }

    /// A label or text as the graphic, e.g. an icon font, takes the text color for a background.
    @DisplayName("A label as the graphic of a focused menu item is readable on the fill")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testLabelGraphicOfFocusedMenuItemIsReadable(ColorScheme scheme) {
        runOnFxThread(() -> {
            Label graphic = new Label("Graphic");
            ContextMenu contextMenu = new ContextMenu(new MenuItem("Item", graphic));
            Stage stage = stage(scheme);
            contextMenu.show(stage);
            Region item = region(popupRoot(stage), ".menu-item");

            state(item, "focused");
            assertEquals(Colors.of(scheme).primaryForeground(), graphic.getTextFill());
        });
    }

    @DisplayName("The shortcut of a menu item is muted, on the focus it has the text color of the fill")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testMenuItemShortcutIsMuted(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            MenuItem menuItem = new MenuItem("Copy");
            menuItem.setAccelerator(KeyCombination.keyCombination("Shortcut+C"));
            ContextMenu contextMenu = new ContextMenu(menuItem);
            Stage stage = stage(scheme);
            contextMenu.show(stage);
            Region item = region(popupRoot(stage), ".menu-item");
            Labeled shortcut = (Labeled) item.lookup(".accelerator-text");

            assertEquals(colors.mutedForeground(), shortcut.getTextFill());
            state(item, "focused");
            assertEquals(colors.primaryForeground(), shortcut.getTextFill());
        });
    }

    @DisplayName("The marks of the menu items are visible on the menu and on the focus")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testMenuItemMarksAreVisible(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Region menu = showContextMenu(scheme);

            for (String mark : List.of(".radio-menu-item .radio", ".check-menu-item .check", ".menu .arrow")) {
                Region markItem = (Region) region(menu, mark).getParent().getParent();
                assertEquals(colors.foreground(), fill(region(menu, mark)), mark);
                state(markItem, "focused");
                assertEquals(colors.primaryForeground(), fill(region(menu, mark)), mark);
            }
        });
    }

    @DisplayName("The scroll arrows of a context menu are visible and filled when hovered")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testContextMenuScrollArrowsAreVisible(ColorScheme scheme) {
        runOnFxThread(() -> {
            Region menu = showContextMenu(scheme);

            assertEquals(2, menu.lookupAll(".scroll-arrow").size());
            for (Node node : menu.lookupAll(".scroll-arrow")) {
                Region scrollArrow = (Region) node;
                Region arrow = (Region) scrollArrow.getChildrenUnmodifiable().getFirst();
                assertVisible(fill(arrow), fill(menu));
                state(scrollArrow, "hover");
                assertEquals(Colors.of(scheme).mutedHover(), fill(scrollArrow));
                assertVisible(fill(arrow), fill(scrollArrow));
                assertNull(arrow.getEffect());
            }
        });
    }

    @DisplayName("A menu bar has the background with a border, its hovered, focused and showing menus are primary")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testMenuBarHasTheBackgroundWithPrimaryMenus(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            // A graphic has the text color of Modena for a menu button, and for a background when hovered
            Region onBar = probe("-fx-text-base-color");
            Region onFill = probe("-fx-text-background-color");
            MenuBar menuBar = new MenuBar(new Menu("File", new HBox(onBar, onFill)), new Menu("Edit"),
                    new Menu("View"));
            render(scheme, menuBar);
            assertEquals(colors.foreground(), fill(onBar));

            List<Node> menus = List.copyOf(menuBar.lookupAll(".menu-button"));
            assertEquals(List.of(colors.background()), fills(menuBar));
            assertEquals(colors.border(), menuBar.getBorder().getStrokes().getFirst().getBottomStroke());
            assertEquals(new Insets(0, 0, 1, 0), menuBar.getBorder().getInsets());

            List<String> states = List.of("hover", "focused", "showing");
            for (int i = 0; i < states.size(); i++) {
                Region menu = (Region) menus.get(i);
                Label label = (Label) menu.lookup(".label");
                assertNull(menu.getBackground());
                assertEquals(Insets.EMPTY, menu.getBorder().getInsets());
                assertEquals(colors.foreground(), label.getTextFill());

                state(menu, states.get(i));
                assertEquals(0, radius(menu));
                assertEquals(colors.primary(), fills(menu).getLast());
                assertEquals(List.of(Insets.EMPTY, new Insets(1)), insets(menu));
                assertEquals(colors.primaryForeground(), label.getTextFill());
            }
            assertEquals(colors.primaryForeground(), fill(onFill));
        });
    }

    @DisplayName("The mnemonic underline of a hovered menu button has the color of its text, also in a menu bar")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testMnemonicUnderlineOfMenuButtonHasTheTextColor(ColorScheme scheme) {
        runOnFxThread(() -> {
            MenuBar menuBar = new MenuBar(new Menu("_Edit"));
            HBox box = new HBox(menuBar, new MenuButton("_Outline"),
                    styled(new MenuButton("_Ghost"), Styles.GHOST), styled(new MenuButton("_Primary"), Styles.PRIMARY));
            render(scheme, box);

            for (Node button : box.lookupAll(".menu-button")) {
                state(button, "hover");
                Label label = (Label) button.lookup(".label");
                state(label, "show-mnemonics");
                applyCssAndLayout(box);
                assertEquals(label.getTextFill(), ((Shape) label.lookup(".mnemonic-underline")).getStroke());
            }
        });
    }

    @DisplayName("The menus of a menu bar and a menu button have readable items and marks, not those of the button")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testMenuItemsOfMenuButtonsAreReadable(ColorScheme scheme) {
        runOnFxThread(() -> {
            Menu menu = new Menu("File", null, new Menu("Menu"));
            MenuButton menuButton = new MenuButton("Menu", null, new Menu("Menu"));
            Stage stage = stage(scheme, new HBox(new MenuBar(menu), menuButton));

            for (Runnable show : List.<Runnable>of(menu::show, menuButton::show)) {
                show.run();
                Parent popup = popupRoot(stage);
                Paint fill = fill(region(popup, ".context-menu > .context-menu"));
                assertReadable(textFill(popup, ".menu-item > .label"), fill);
                assertVisible(fill(region(popup, ".right-container > .arrow")), fill);
                menu.hide();
                menuButton.hide();
            }
        });
    }

    /// Shows a context menu with a plain item with a graphic, a custom, a menu, a radio and a check item and returns
    /// the menu.
    private static Region showContextMenu(ColorScheme scheme) {
        RadioMenuItem radioItem = new RadioMenuItem("Radio");
        radioItem.setSelected(true);
        CheckMenuItem checkItem = new CheckMenuItem("Check");
        checkItem.setSelected(true);
        Region graphic = styled(probe("-fx-text-base-color"), "graphic");
        ContextMenu contextMenu = new ContextMenu(new MenuItem("Item", graphic),
                new CustomMenuItem(styled(new Label("Custom"), "custom")), new Menu("Menu"), radioItem, checkItem);
        Stage stage = stage(scheme);
        contextMenu.show(stage);
        return region(popupRoot(stage), ".context-menu > .context-menu");
    }
}
