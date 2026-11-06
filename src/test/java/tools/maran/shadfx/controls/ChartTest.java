package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Line;
import javafx.scene.shape.Path;
import javafx.scene.shape.Shape;
import javafx.scene.text.Text;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the charts: axes, grid lines and the chart colors.
///
/// @author Marius Hanl
class ChartTest extends ThemedBaseTest {

    @DisplayName("The chart axis is visible, the grid lines use the border and the zero line the input")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testChartAxisIsVisibleAndGridLinesUseTheBorder(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            LineChart<Number, Number> chart = new LineChart<>(new NumberAxis(), new NumberAxis());
            render(scheme, new StackPane(chart));
            NumberAxis axis = (NumberAxis) chart.getXAxis();
            Text tickLabel = (Text) axis.getChildrenUnmodifiable().stream()
                    .filter(Text.class::isInstance)
                    .findFirst()
                    .orElseThrow();

            // Muted like the tick labels of shadcn/ui, not the fill of a text
            assertEquals(colors.mutedForeground(), axis.getTickLabelFill());
            assertEquals(axis.getTickLabelFill(), tickLabel.getFill());
            assertVisible(((Path) chart.getXAxis().lookup(".axis-tick-mark")).getStroke(), colors.background());
            for (String direction : List.of("vertical", "horizontal")) {
                assertEquals(colors.border(), ((Path) chart.lookup(".chart-" + direction + "-grid-lines")).getStroke());
                // Like the axis, Modena's is nearly the text color
                assertEquals(colors.input(), ((Line) chart.lookup(".chart-" + direction + "-zero-line")).getStroke());
            }
        });
    }

    /// Series 5 to 7 repeat the shapes of series 0 to 2.
    @DisplayName("The scatter symbols of series 5 to 7 are hollow")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testScatterSymbolsOfTheLastSeriesAreHollow(ColorScheme scheme) {
        runOnFxThread(() -> {
            ScatterChart<Number, Number> chart = new ScatterChart<>(new NumberAxis(), new NumberAxis());
            chart.setAnimated(false);
            for (int i = 0; i < 8; i++) {
                chart.getData().add(new XYChart.Series<>(FXCollections.observableArrayList(new XYChart.Data<>(i, i))));
            }
            render(scheme, new StackPane(chart));

            for (int i = 0; i < 8; i++) {
                List<Paint> fills = fills(region(chart, ".default-color" + i + ".chart-symbol"));
                assertEquals(i >= 5 ? 2 : 1, fills.size(), "Series " + i);
                if (i >= 5) {
                    assertEquals(Colors.of(scheme).background(), fills.getLast());
                }
            }
        });
    }

    @DisplayName("A chart in a card has the background of the card")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testChartInACardHasTheCardBackground(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            LineChart<Number, Number> line = new LineChart<>(new NumberAxis(), new NumberAxis());
            line.setAnimated(false);
            line.getData().add(new XYChart.Series<>(FXCollections.observableArrayList(new XYChart.Data<>(1, 1))));
            PieChart pie = new PieChart(FXCollections.observableArrayList(new PieChart.Data("Slice", 1)));
            pie.setAnimated(false);
            render(scheme, styled(new HBox(line, pie), Styles.CARD));

            assertEquals(colors.card(), fill(region(line, ".chart-plot-background")));
            assertEquals(colors.card(), fills(region(line, ".chart-line-symbol")).getLast());
            assertEquals(colors.card(), region(pie, ".chart-pie").getBorder().getStrokes().getFirst().getTopStroke());
        });
    }

    @DisplayName("Chart tick labels have the text size")
    @Test
    void testChartTickLabelsHaveTheTextSize() {
        runOnFxThread(() -> {
            NumberAxis axis = new NumberAxis();
            Label reference = new Label("Reference");
            render(ColorScheme.LIGHT, new HBox(reference, axis));

            assertEquals(reference.getFont().getSize(), axis.getTickLabelFont().getSize(), 0.05);
        });
    }

    @DisplayName("The label lines of a pie chart are visible")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testPieChartLabelLinesAreVisible(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            PieChart chart = new PieChart(FXCollections.observableArrayList(new PieChart.Data("Slice", 1)));
            render(scheme, new StackPane(chart));

            Paint line = ((Shape) chart.lookup(".chart-pie-label-line")).getStroke();
            assertEquals(colors.input(), line);
        });
    }

    @DisplayName("The slice of a negative value in a pie chart and its legend symbol are not filled, unlike Modena's white")
    @Test
    void testNegativePieSliceIsNotFilled() {
        runOnFxThread(() -> {
            PieChart chart = new PieChart(FXCollections.observableArrayList(new PieChart.Data("Positive", 1),
                    new PieChart.Data("Negative", -1)));
            render(ColorScheme.LIGHT, new StackPane(chart));

            for (Node slice : chart.lookupAll(".negative.chart-pie")) {
                assertNull(((Region) slice).getBackground(), slice::toString);
            }
            assertEquals(2, chart.lookupAll(".negative.chart-pie").size());
        });
    }

    @DisplayName("Lines, bars, pie slices, areas, scatter symbols and bubbles cycle through the chart colors")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testChartNodesCycleThroughTheChartColors(ColorScheme scheme) {
        runOnFxThread(() -> {
            LineChart<Number, Number> line = new LineChart<>(new NumberAxis(), new NumberAxis());
            BarChart<String, Number> bar = new BarChart<>(new CategoryAxis(), new NumberAxis());
            AreaChart<Number, Number> area = new AreaChart<>(new NumberAxis(), new NumberAxis());
            ScatterChart<Number, Number> scatter = new ScatterChart<>(new NumberAxis(), new NumberAxis());
            BubbleChart<Number, Number> bubble = new BubbleChart<>(new NumberAxis(), new NumberAxis());
            PieChart pie = new PieChart();
            for (int i = 0; i < 9; i++) {
                line.getData().add(new XYChart.Series<>(
                        FXCollections.observableArrayList(new XYChart.Data<>(0, i), new XYChart.Data<>(1, i))));
                bar.getData().add(new XYChart.Series<>(FXCollections.observableArrayList(new XYChart.Data<>("C", 1))));
                area.getData().add(new XYChart.Series<>(
                        FXCollections.observableArrayList(new XYChart.Data<>(0, i), new XYChart.Data<>(1, i))));
                scatter.getData().add(new XYChart.Series<>(
                        FXCollections.observableArrayList(new XYChart.Data<>(i, i))));
                bubble.getData().add(new XYChart.Series<>(
                        FXCollections.observableArrayList(new XYChart.Data<>(i, i, 1))));
                pie.getData().add(new PieChart.Data("Slice " + i, 1));
            }
            List.of(line, bar, area, scatter, bubble, pie).forEach(chart -> chart.setAnimated(false));
            Region colors = probe("-chart-1, -chart-2, -chart-3, -chart-4, -chart-5, -chart-6, -chart-7, -chart-8");
            render(scheme, new HBox(line, bar, area, scatter, bubble, pie, colors));

            List<Paint> chartColors = fills(colors);
            for (int i = 0; i < 9; i++) {
                Paint color = chartColors.get(i % 8);
                assertEquals(color, ((Path) line.getData().get(i).getNode()).getStroke(), "Line " + i);
                assertEquals(color, fill((Region) bar.getData().get(i).getData().getFirst().getNode()), "Bar " + i);
                assertEquals(color, fill((Region) pie.getData().get(i).getNode()), "Slice " + i);
                List<Node> areaPaths = ((Group) area.getData().get(i).getNode()).getChildren();
                assertEquals(color, ((Path) areaPaths.getFirst()).getFill(), "Area " + i);
                assertEquals(color, ((Path) areaPaths.getLast()).getStroke(), "Area line " + i);
                assertEquals(color, fill((Region) scatter.getData().get(i).getData().getFirst().getNode()),
                        "Scatter " + i);
                Region bubbleNode = (Region) bubble.getData().get(i).getData().getFirst().getNode();
                Color bubbleFill = (Color) fill(bubbleNode);
                assertEquals(color, border(bubbleNode), "Bubble " + i);
                assertEquals(color, Color.color(bubbleFill.getRed(), bubbleFill.getGreen(), bubbleFill.getBlue()),
                        "Bubble " + i);
            }
        });
    }

    /// Adjacent chart colors are below 3:1 (WCAG 1.4.11), the plot background between them separates them.
    @DisplayName("The segments of a stacked bar have a gap to the next one")
    @Test
    void testStackedBarSegmentsAreSeparated() {
        runOnFxThread(() -> {
            StackedBarChart<String, Number> vertical = new StackedBarChart<>(new CategoryAxis(), new NumberAxis());
            StackedBarChart<Number, String> horizontal = new StackedBarChart<>(new NumberAxis(), new CategoryAxis());
            for (int i = 0; i < 2; i++) {
                vertical.getData().add(new XYChart.Series<>(
                        FXCollections.observableArrayList(new XYChart.Data<>("C", 1))));
                horizontal.getData().add(new XYChart.Series<>(
                        FXCollections.observableArrayList(new XYChart.Data<>(1, "C"))));
            }
            render(ColorScheme.LIGHT, new HBox(vertical, horizontal));

            assertEquals(List.of(new Insets(1, 0, 0, 0)), insets(region(vertical, ".chart-bar")));
            assertEquals(List.of(new Insets(0, 1, 0, 0)), insets(region(horizontal, ".chart-bar")));
        });
    }

    @DisplayName("A chart node without series color uses the first chart color")
    @Test
    void testChartNodeWithoutSeriesColorUsesTheFirstChartColor() {
        runOnFxThread(() -> {
            Region firstColor = probe("-chart-1");
            Region symbol = styled(new Region(), "chart-symbol");
            Region bar = styled(new Region(), "chart-bar");
            Region pie = styled(new Region(), "chart-pie");
            Region bubble = styled(new Region(), "chart-bubble");
            Region lineSymbol = styled(new Region(), "chart-line-symbol");
            Region areaSymbol = styled(new Region(), "chart-area-symbol");
            Region legendSymbol = styled(new Region(), "chart-legend-item-symbol", "chart-area-symbol");
            Path line = styled(new Path(), "chart-series-line");
            Path areaLine = styled(new Path(), "chart-series-area-line");
            Path areaFill = styled(new Path(), "chart-series-area-fill");
            render(ColorScheme.DARK, new StackPane(firstColor, symbol, bar, pie, bubble, lineSymbol, areaSymbol,
                    legendSymbol, line, areaLine, areaFill));
            Paint chart = fill(firstColor);

            for (Region node : List.of(symbol, bar, pie, legendSymbol)) {
                assertEquals(List.of(chart), fills(node), node::toString);
            }
            for (Region node : List.of(lineSymbol, areaSymbol)) {
                assertEquals(List.of(chart, Colors.DARK.background()), fills(node), node::toString);
            }
            assertEquals(new Insets(5), legendSymbol.getPadding());
            assertEquals(chart, line.getStroke());
            assertEquals(chart, areaLine.getStroke());
            assertEquals(chart, areaFill.getFill());
            // Translucent, as areas and bubbles overlap, the bubble with an opaque ring for 3:1
            assertEquals(0.2, areaFill.getOpacity(), EPS);
            Color bubbleFill = (Color) fill(bubble);
            assertEquals(chart, Color.color(bubbleFill.getRed(), bubbleFill.getGreen(), bubbleFill.getBlue()));
            assertEquals(0.7, bubbleFill.getOpacity(), 0.01);
            assertEquals(chart, border(bubble));
            assertEquals(1, bubble.getOpacity(), EPS);
        });
    }

    @DisplayName("The legend symbols of line, bar, bubble and pie charts are the same solid square")
    @Test
    void testLegendSymbolsOfEveryChartAreTheSameSquare() {
        runOnFxThread(() -> {
            LineChart<Number, Number> lineChart = new LineChart<>(new NumberAxis(), new NumberAxis());
            lineChart.getData().add(new XYChart.Series<>("Series", FXCollections.observableArrayList()));
            BarChart<String, Number> barChart = new BarChart<>(new CategoryAxis(), new NumberAxis());
            barChart.getData().add(new XYChart.Series<>("Series", FXCollections.observableArrayList()));
            BarChart<Number, String> horizontalBarChart = new BarChart<>(new NumberAxis(), new CategoryAxis());
            horizontalBarChart.getData().add(new XYChart.Series<>("Series", FXCollections.observableArrayList()));
            BubbleChart<Number, Number> bubbleChart = new BubbleChart<>(new NumberAxis(), new NumberAxis());
            bubbleChart.getData().add(new XYChart.Series<>("Series", FXCollections.observableArrayList()));
            PieChart pieChart = new PieChart(FXCollections.observableArrayList(new PieChart.Data("Slice", 1)));
            Region firstColor = probe("-chart-1");
            render(ColorScheme.LIGHT, new HBox(lineChart, barChart, horizontalBarChart, bubbleChart, pieChart,
                    firstColor));

            for (Node chart : List.of(lineChart, barChart, horizontalBarChart, bubbleChart, pieChart)) {
                Region symbol = region(chart, ".chart-legend-item-symbol");
                assertEquals(List.of(fill(firstColor)), fills(symbol), chart::toString);
                assertEquals(List.of(Insets.EMPTY), insets(symbol), chart::toString);
                assertNull(symbol.getBorder(), chart::toString);
                assertEquals(new Insets(5), symbol.getPadding(), chart::toString);
                assertNull(region(chart, ".chart-legend").getBackground(), chart::toString);
            }
        });
    }

    /// The shapes tell the series apart, not only the colors (WCAG 1.4.1).
    @DisplayName("The legend symbol of a scatter chart is the symbol of its series")
    @Test
    void testScatterLegendSymbolIsTheSymbolOfItsSeries() {
        runOnFxThread(() -> {
            ScatterChart<Number, Number> chart = new ScatterChart<>(new NumberAxis(), new NumberAxis());
            chart.setAnimated(false);
            for (int i = 0; i < 8; i++) {
                chart.getData().add(new XYChart.Series<>(FXCollections.observableArrayList(new XYChart.Data<>(i, i))));
            }
            render(ColorScheme.LIGHT, new StackPane(chart));

            List<Node> legend = List.copyOf(chart.lookupAll(".chart-legend-item-symbol"));
            for (int i = 0; i < 8; i++) {
                Region symbol = (Region) chart.getData().get(i).getData().getFirst().getNode();
                Region legendSymbol = (Region) legend.get(i);
                assertEquals(fills(symbol), fills(legendSymbol), "Series " + i);
                assertEquals(symbol.getPadding(), legendSymbol.getPadding(), "Series " + i);
                assertEquals(symbol.getShape() == null, legendSymbol.getShape() == null, "Series " + i);
            }
        });
    }
}
