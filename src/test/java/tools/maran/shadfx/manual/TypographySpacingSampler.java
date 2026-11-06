package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.block;
import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.styled;
import static tools.maran.shadfx.manual.Samples.wrapped;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;

import tools.maran.shadfx.Styles;

/// Shows the heading, font and spacing classes of the theme.
///
/// @author Marius Hanl
final class TypographySpacingSampler {

    private static final List<String> PADDINGS = List.of(Styles.P_0, Styles.P_1, Styles.P_2, Styles.P_3, Styles.P_4,
            Styles.P_5, Styles.P_6, Styles.P_7, Styles.P_8);
    private static final List<String> GAPS = List.of(Styles.GAP_0, Styles.GAP_1, Styles.GAP_2, Styles.GAP_3,
            Styles.GAP_4, Styles.GAP_5, Styles.GAP_6, Styles.GAP_7, Styles.GAP_8);

    private TypographySpacingSampler() {
    }

    static ScrollPane view() {
        VBox fonts = styled(new VBox(), "block");
        Stream.of(Styles.H1, Styles.H2, Styles.H3, Styles.H4, Styles.H5, Styles.H6)
                .forEach(styleClass -> fonts.getChildren().add(styled(new Label("." + styleClass), styleClass)));
        // The body text between the headings and the smaller text
        fonts.getChildren().add(new Label("Body"));
        Stream.of(Styles.SMALL, Styles.BOLD, Styles.ITALIC, Styles.UNDERLINE, Styles.MONOSPACE)
                .forEach(styleClass -> fonts.getChildren().add(styled(new Label("." + styleClass), styleClass)));

        VBox spacing = styled(new VBox(
                block("Padding", samples(PADDINGS, padding -> new StackPane(new Label("." + padding)))),
                block("HBox gap", samples(GAPS, gap -> new HBox(new Label("." + gap), new Label("…")))),
                block("VBox gap", samples(GAPS, gap -> new VBox(new Label("." + gap), new Label("…")))),
                block("GridPane gap", samples(GAPS, TypographySpacingSampler::grid)),
                block("FlowPane gap", samples(GAPS, TypographySpacingSampler::flow)),
                block("TilePane gap", samples(GAPS, TypographySpacingSampler::tile))), "column");
        HBox.setHgrow(spacing, Priority.ALWAYS);
        VBox typography = block("Headings and fonts", fonts);
        typography.setMinWidth(Region.USE_PREF_SIZE);
        return page(styled(new HBox(typography, spacing), "columns"));
    }

    /// A container per style class, styled with it.
    private static FlowPane samples(List<String> styleClasses, Function<String, Pane> container) {
        return wrapped(styleClasses.stream().map(styleClass -> sample(container.apply(styleClass), styleClass))
                .toArray(Node[]::new));
    }

    private static GridPane grid(String gap) {
        GridPane grid = new GridPane();
        grid.addRow(0, new Label("." + gap), new Label("…"));
        grid.addRow(1, new Label("…"), new Label("…"));
        return grid;
    }

    /// Two items per row, as it wraps after the first two.
    private static FlowPane flow(String gap) {
        Label first = new Label("." + gap);
        Label second = new Label("…");
        FlowPane flow = new FlowPane(first, second, new Label("…"), new Label("…"));
        flow.prefWrapLengthProperty()
                .bind(first.widthProperty().add(flow.hgapProperty()).add(second.widthProperty()));
        return flow;
    }

    private static TilePane tile(String gap) {
        TilePane tile = new TilePane(new Label("." + gap), new Label("…"), new Label("…"), new Label("…"));
        tile.setPrefColumns(2);
        return tile;
    }

    /// Shows the padding or gaps as the background of the container around the ones of its labels.
    private static Pane sample(Pane container, String styleClass) {
        return styled(container, "sample", styleClass);
    }
}
