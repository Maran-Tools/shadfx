package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.defaultButton;
import static tools.maran.shadfx.manual.Samples.group;
import static tools.maran.shadfx.manual.Samples.items;
import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.section;
import static tools.maran.shadfx.manual.Samples.splitMenuButton;
import static tools.maran.shadfx.manual.Samples.styled;

import java.util.function.Supplier;
import java.util.stream.IntStream;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Pagination;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Slider;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCombination;

import tools.maran.shadfx.Styles;

/// Shows the buttons, ranges, bars and dialogs in the states the theme styles.
///
/// @author Marius Hanl
final class ControlSampler {

    private ControlSampler() {
    }

    static ScrollPane view() {
        return page(section("Buttons", buttons()),
                section("Ranges", ranges()),
                section("Bars", bars()),
                section("Dialogs", dialogs()));
    }

    private static Node[] buttons() {
        Button cancelButton = new Button("Cancel");
        cancelButton.setCancelButton(true);

        Button tooltipButton = new Button("Tooltip");
        tooltipButton.setTooltip(new Tooltip("A tooltip"));

        Label contextMenuLabel = new Label("Right click for a context menu");
        contextMenuLabel.setContextMenu(new ContextMenu(menuItems()));

        // Taller than the screen, so the menu scrolls with arrows
        MenuButton longMenuButton = new MenuButton("Long menu", null, IntStream.rangeClosed(1, 60)
                .mapToObj(i -> new MenuItem("Item " + i))
                .toArray(MenuItem[]::new));

        ToggleButton toggleButton = new ToggleButton("Toggle");
        ToggleButton selectedToggleButton = new ToggleButton("Selected");
        selectedToggleButton.setSelected(true);

        RadioButton[] radioButtons = { new RadioButton("Radio"), new RadioButton("Selected") };
        group(1, radioButtons);

        CheckBox selectedCheckBox = new CheckBox("Selected");
        selectedCheckBox.setSelected(true);
        CheckBox indeterminateCheckBox = new CheckBox("Indeterminate");
        indeterminateCheckBox.setAllowIndeterminate(true);
        indeterminateCheckBox.setIndeterminate(true);

        Hyperlink visitedHyperlink = new Hyperlink("Visited");
        visitedHyperlink.setVisited(true);

        return new Node[] {
                new Button("Button"), defaultButton("Default"), cancelButton, tooltipButton, contextMenuLabel,
                toggleButton, selectedToggleButton,
                radioButtons[0], radioButtons[1],
                new CheckBox("Check box"), selectedCheckBox, indeterminateCheckBox,
                new Hyperlink("Hyperlink"), visitedHyperlink,
                new MenuButton("Menu button", null, menuItems()),
                splitMenuButton("Split menu button", null, menuItems()), longMenuButton
        };
    }

    private static MenuItem[] menuItems() {
        MenuItem shortcut = new MenuItem("Shortcut");
        shortcut.setAccelerator(KeyCombination.keyCombination("Shortcut+S"));
        MenuItem disabled = new MenuItem("Disabled");
        disabled.setDisable(true);
        CheckMenuItem check = new CheckMenuItem("Check");
        check.setSelected(true);
        RadioMenuItem[] radios = { new RadioMenuItem("Radio"), new RadioMenuItem("Radio") };
        group(0, radios);
        CustomMenuItem custom = new CustomMenuItem(new Slider(), false);
        CustomMenuItem customLabel = new CustomMenuItem(new Label("Custom label"));
        Menu submenu = new Menu("Submenu", null, new MenuItem("One"), new MenuItem("Two"));

        return new MenuItem[] { shortcut, disabled, new SeparatorMenuItem(), check, radios[0], radios[1],
                new SeparatorMenuItem(), custom, customLabel, submenu };
    }

    private static Node[] ranges() {
        Slider verticalSlider = new Slider(0, 100, 50);
        verticalSlider.setOrientation(Orientation.VERTICAL);

        Slider ticksSlider = new Slider(0, 100, 50);
        ticksSlider.setShowTickMarks(true);
        ticksSlider.setShowTickLabels(true);

        ScrollBar horizontalScrollBar = new ScrollBar();
        horizontalScrollBar.setValue(50);

        ScrollBar verticalScrollBar = new ScrollBar();
        verticalScrollBar.setOrientation(Orientation.VERTICAL);
        verticalScrollBar.setValue(50);

        return new Node[] {
                new Slider(0, 100, 50), ticksSlider, verticalSlider,
                new ProgressBar(0.5), new ProgressBar(), new ProgressIndicator(0.5), new ProgressIndicator(1),
                new ProgressIndicator(),
                horizontalScrollBar, verticalScrollBar,
                separator(Orientation.HORIZONTAL), separator(Orientation.VERTICAL)
        };
    }

    private static Separator separator(Orientation orientation) {
        return styled(new Separator(orientation), "separator-sample");
    }

    private static Node[] bars() {
        MenuBar menuBar = new MenuBar(new Menu("File", null, menuItems()),
                new Menu("Edit", null, new MenuItem("Copy"), new MenuItem("Paste")));

        ToolBar toolBar = new ToolBar(new Button("Tool"), new Separator(Orientation.VERTICAL), new ToggleButton("Bar"));

        // Too small for its items, so the overflow button appears.
        ToolBar overflowToolBar = styled(new ToolBar(new Button("Tool"), new Button("Overflow"), new Button("Items")),
                "overflow-sample");

        ToolBar verticalToolBar = new ToolBar(new Button("Tool"), new Button("Bar"));
        verticalToolBar.setOrientation(Orientation.VERTICAL);

        // The border faces the content, which is above or left of these
        ToolBar bottomToolBar = styled(new ToolBar(new Button("Bottom"), new Button("Bar")), "bottom");
        ToolBar rightToolBar = styled(new ToolBar(new Button("Right"), new Button("Bar")), "right");
        rightToolBar.setOrientation(Orientation.VERTICAL);

        // Only the default button is primary, unless a button has a variant
        ButtonBar buttonBar = new ButtonBar();
        buttonBar.getButtons().addAll(defaultButton("Yes"), new Button("No"),
                styled(new Button("Delete"), Styles.DESTRUCTIVE));

        return new Node[] { menuBar, toolBar, overflowToolBar, bottomToolBar, verticalToolBar, rightToolBar,
                buttonBar, pagination(), styled(pagination(), Pagination.STYLE_CLASS_BULLET) };
    }

    private static Pagination pagination() {
        Pagination pagination = new Pagination(10);
        pagination.setPageFactory(page -> new Label("Page " + (page + 1)));
        return pagination;
    }

    private static Node[] dialogs() {
        DialogPane dialogPane = new DialogPane();
        dialogPane.setHeaderText("Dialog pane");
        dialogPane.setContentText("Default, cancel and other buttons");
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL, ButtonType.APPLY);
        DialogPane withoutHeader = new DialogPane();
        withoutHeader.setContentText("Without a header");
        withoutHeader.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        return new Node[] {
                dialogPane,
                withoutHeader,
                dialogButton(Alert.AlertType.INFORMATION),
                dialogButton(Alert.AlertType.CONFIRMATION),
                dialogButton(Alert.AlertType.WARNING),
                dialogButton(Alert.AlertType.ERROR),
                dialogButton("Expandable", ControlSampler::expandableDialog),
                dialogButton("Text input", () -> new TextInputDialog("Text")),
                dialogButton("Choice", () -> new ChoiceDialog<>("Alpha", items())),
                unownedDialogButton()
        };
    }

    private static Button dialogButton(Alert.AlertType type) {
        return dialogButton(Samples.name(type), () -> new Alert(type, "Some content"));
    }

    private static Button dialogButton(String name, Supplier<Dialog<?>> dialog) {
        Button button = new Button(name);
        button.setOnAction(_ -> show(button, dialog.get()));
        return button;
    }

    /// An error dialog with details to show and hide, like an exception dialog.
    private static Dialog<?> expandableDialog() {
        Alert alert = new Alert(Alert.AlertType.ERROR, "Something went wrong");
        TextArea details = new TextArea("""
                java.lang.IllegalStateException: Something went wrong
                    at tools.maran.shadfx.manual.ControlSampler.expandableDialog(ControlSampler.java)
                    at javafx.base/com.sun.javafx.event.CompositeEventHandler.dispatchBubblingEvent""");
        details.setEditable(false);
        alert.getDialogPane().setExpandableContent(details);
        return alert;
    }

    /// Without an owner, a dialog needs the stylesheets itself.
    private static Button unownedDialogButton() {
        Button button = new Button("Without owner");
        button.setOnAction(_ -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "A dialog without an owner");
            alert.getDialogPane().getScene().getStylesheets().setAll(button.getScene().getStylesheets());
            alert.show();
        });
        return button;
    }

    private static void show(Button button, Dialog<?> dialog) {
        dialog.initOwner(button.getScene().getWindow());
        dialog.show();
    }
}
