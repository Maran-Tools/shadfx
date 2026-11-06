package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.section;
import static tools.maran.shadfx.manual.Samples.styled;

import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.geometry.Orientation;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.TextAlignment;

/// Shows the titled panes, tab panes, split panes and scroll panes with different contents.
///
/// @author Marius Hanl
final class ContainerSampler {

    private ContainerSampler() {
    }

    static ScrollPane view() {
        return page(section("Titled panes", titledPanes()),
                section("Tab panes", tabPane(Side.TOP), tabPane(Side.TOP, TabPane.STYLE_CLASS_FLOATING),
                        tabPane(Side.BOTTOM), tabPane(Side.LEFT), tabPane(Side.LEFT, TabPane.STYLE_CLASS_FLOATING),
                        tabPane(Side.RIGHT)),
                section("Split panes", splitPanes()),
                section("Scroll panes", scrollPane("scroll pane"),
                        styled(scrollPane("edge-to-edge"), "edge-to-edge")));
    }

    private static Node[] titledPanes() {
        TitledPane titledPane = titledPane("Titled pane", contentSample("titled pane"));
        TitledPane collapsedPane = titledPane("Collapsed", contentSample("collapsed"));
        collapsedPane.setExpanded(false);

        // A pane, a text, a text area, a list and a table as the content
        TitledPane first = titledPane("First", contentSample("accordion"));
        Accordion accordion = styled(new Accordion(first, titledPane("Text", textContent()),
                titledPane("Text area", EditorSampler.textArea(true)),
                titledPane("List", VirtualizedSampler.listView()),
                titledPane("Table", VirtualizedSampler.tableView())), "accordion-sample");
        accordion.setExpandedPane(first);

        return new Node[] { titledPane, collapsedPane, accordion };
    }

    private static Node[] splitPanes() {
        SplitPane horizontalSplit = styled(
                new SplitPane(new StackPane(new Label("Left")), new StackPane(new Label("Right"))), "container-sample");

        SplitPane verticalSplit = styled(
                new SplitPane(new StackPane(new Label("Top")), new StackPane(new Label("Bottom"))), "container-sample");
        verticalSplit.setOrientation(Orientation.VERTICAL);

        // A text area that fills an item has its focus ring inside
        SplitPane textAreaSplit = styled(new SplitPane(new TextArea("Text area"), new StackPane(new Label("Right"))),
                "container-sample");

        return new Node[] { horizontalSplit, verticalSplit, textAreaSplit };
    }

    /// Scrolled to the label in the middle of its content.
    private static ScrollPane scrollPane(String what) {
        ScrollPane scrollPane = styled(new ScrollPane(styled(contentSample(what), "large-content-sample")),
                "container-sample");
        scrollPane.setHvalue(0.5);
        scrollPane.setVvalue(0.5);
        return scrollPane;
    }

    /// Different controls as the content, and enough tabs for the down button to appear.
    private static TabPane tabPane(Side side, String... styleClasses) {
        String what = Stream.concat(Stream.of(side.name().toLowerCase(Locale.ROOT)), Stream.of(styleClasses))
                .collect(Collectors.joining(" ")) + " tab pane";
        TabPane tabPane = styled(new TabPane(new Tab("Content", contentSample(what)),
                new Tab("Table", VirtualizedSampler.tableView()), new Tab("Text area", new TextArea("Text area")),
                new Tab("List", VirtualizedSampler.listView())), "tab-pane-sample");
        tabPane.getStyleClass().addAll(styleClasses);
        IntStream.rangeClosed(5, 10)
                .forEach(i -> tabPane.getTabs().add(new Tab("Tab " + i, contentSample(what))));
        tabPane.getTabs().get(4).setDisable(true);
        tabPane.setSide(side);
        return tabPane;
    }

    /// Not animated, so it shows its expanded or collapsed look at once.
    private static TitledPane titledPane(String title, Node content) {
        TitledPane titledPane = new TitledPane(title, content);
        titledPane.setAnimated(false);
        return titledPane;
    }

    /// A wrapped text, which shows the padding of a content without a background of its own.
    private static Label textContent() {
        Label text = new Label("A text as the content, which wraps at the width of its container.");
        text.setWrapText(true);
        return text;
    }

    /// A filled rectangle, which shows where the content of a container begins and ends.
    private static StackPane contentSample(String what) {
        Label label = new Label("Content\n" + what);
        label.setTextAlignment(TextAlignment.CENTER);
        return styled(new StackPane(label), "content-sample");
    }
}
