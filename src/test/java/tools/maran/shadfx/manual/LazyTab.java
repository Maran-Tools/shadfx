package tools.maran.shadfx.manual;

import java.util.List;
import java.util.stream.Stream;

import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/// A tab whose content is in the scene only while it is selected, so a theme change only restyles the shown page.
///
/// @author Marius Hanl
final class LazyTab extends Tab {

    private final Node lazyContent;
    private final List<Option> options;
    private List<Option> activeOptions = activeOptions();

    /// A tab with a page and the options its samples use besides [Option#DISABLED].
    LazyTab(String text, ScrollPane page, Option... options) {
        this(text, page, List.of(options));
        // The content, so the page can still be scrolled
        page.getContent().disableProperty().bind(Option.DISABLED.activeProperty());
    }

    LazyTab(String text, TabPane subtabs) {
        this(text, subtabs, List.of());
    }

    private LazyTab(String text, Node content, List<Option> options) {
        super(text, content);
        this.lazyContent = content;
        this.options = options;
    }

    List<Option> options() {
        return options;
    }

    /// Keeps the active options while another tab is shown.
    void saveOptions() {
        activeOptions = activeOptions();
    }

    void restoreOptions() {
        Stream.of(Option.values()).forEach(option -> option.activeProperty().set(activeOptions.contains(option)));
    }

    private static List<Option> activeOptions() {
        return Stream.of(Option.values()).filter(option -> option.activeProperty().get()).toList();
    }

    /// Removes the content from the scene while the tab is not selected. Called after the first layout, so the page
    /// already has its skins and cells when it is shown.
    void detachWhileHidden() {
        selectedProperty().subscribe(selected -> setContent(selected ? lazyContent : null));
    }
}
