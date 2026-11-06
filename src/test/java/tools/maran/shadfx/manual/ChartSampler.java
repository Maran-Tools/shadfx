package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.section;
import static tools.maran.shadfx.manual.Samples.styled;

import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.Chart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.StackedAreaChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ScrollPane;

import tools.maran.shadfx.Styles;

/// Shows every chart with all chart colors, the area chart with three as its areas cover each other, and the variants
/// with their own style classes or layout.
///
/// @author Marius Hanl
final class ChartSampler {

    private static final int SERIES = 8;

    private ChartSampler() {
    }

    static ScrollPane view() {
        return page(section("Charts", charts()), section("Chart variants", chartVariants()));
    }

    private static Node[] charts() {
        return Stream.of(new LineChart<>(new NumberAxis(), new NumberAxis(), numberSeries()),
                        new AreaChart<>(new NumberAxis(), new NumberAxis(), areaSeries()),
                        new StackedAreaChart<>(new NumberAxis(), new NumberAxis(), numberSeries()),
                        new ScatterChart<>(new NumberAxis(), new NumberAxis(), numberSeries()),
                        new BubbleChart<>(new NumberAxis(0, 18, 2), new NumberAxis(0, 12, 2), bubbleSeries()),
                        new BarChart<>(new CategoryAxis(), new NumberAxis(), categorySeries()),
                        new StackedBarChart<>(new CategoryAxis(), new NumberAxis(), categorySeries()),
                        new PieChart(pieData(SERIES)))
                .map(chart -> chart(chart, chart.getClass().getSimpleName()))
                .toArray(Node[]::new);
    }

    /// Variants with their own style classes or layout: no symbols, a zero line, negative and horizontal (stacked)
    /// bars, more slices than chart colors, a legend on the side and a chart in a card.
    private static Node[] chartVariants() {
        LineChart<Number, Number> line = new LineChart<>(new NumberAxis(), new NumberAxis(), numberSeries());
        line.setCreateSymbols(false);
        line.getData().getFirst().getData().add(new XYChart.Data<>(4, -2));

        IntFunction<List<XYChart.Data<Number, String>>> negativeBars = i -> List.of(
                new XYChart.Data<>(2 + i, "A"), new XYChart.Data<>(-i, "B"), new XYChart.Data<>(4 - i, "C"));

        PieChart pie = new PieChart(pieData(SERIES + 2));
        pie.setLegendSide(Side.RIGHT);
        pie.setLabelsVisible(false);

        return new Node[] {
                chart(line, "Without symbols, below zero"),
                chart(new BarChart<>(new NumberAxis(), new CategoryAxis(), series(3, negativeBars)),
                        "Horizontal, negative"),
                chart(new StackedBarChart<>(new NumberAxis(), new CategoryAxis(), series(3, negativeBars)),
                        "Stacked horizontal, negative"),
                chart(pie, "10 slices, legend right"),
                styled(chart(new LineChart<>(new NumberAxis(), new NumberAxis(), numberSeries()), "In a card"),
                        Styles.CARD)
        };
    }

    private static Chart chart(Chart chart, String title) {
        chart.setTitle(title);
        // The tick labels fade in when animated, which screenshots miss
        if (chart instanceof XYChart<?, ?> xyChart) {
            xyChart.getXAxis().setAnimated(false);
            xyChart.getYAxis().setAnimated(false);
        }
        // High enough to show every legend, it hides when it leaves the chart less than 200 px
        return styled(chart, "chart-sample");
    }

    private static ObservableList<PieChart.Data> pieData(int slices) {
        return IntStream.rangeClosed(1, slices)
                .mapToObj(i -> new PieChart.Data("Slice " + i, i))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }

    private static ObservableList<XYChart.Series<Number, Number>> numberSeries() {
        return series(SERIES, i -> List.of(new XYChart.Data<>(1, 1 + i), new XYChart.Data<>(2, 3 + i),
                new XYChart.Data<>(3, 2 + i)));
    }

    /// Fewer series, as every area reaches down to the axis and they would cover each other.
    private static ObservableList<XYChart.Series<Number, Number>> areaSeries() {
        return series(3, i -> List.of(new XYChart.Data<>(1, 4 - i), new XYChart.Data<>(2, 2 * i),
                new XYChart.Data<>(3, 6 - 2 * i)));
    }

    /// The extra value is the radius, in units of the x-axis.
    private static ObservableList<XYChart.Series<Number, Number>> bubbleSeries() {
        return series(SERIES, i -> List.of(new XYChart.Data<>(2 * i - 1, 2 + i, 0.3 + 0.05 * i),
                new XYChart.Data<>(2 * i, 10 - i, 0.8 - 0.05 * i)));
    }

    private static ObservableList<XYChart.Series<String, Number>> categorySeries() {
        return series(SERIES, i -> List.of(new XYChart.Data<>("A", 1 + i), new XYChart.Data<>("B", 3 + i),
                new XYChart.Data<>("C", 2 + i)));
    }

    /// The series 1 to the count, each with the data of its number.
    private static <X, Y> ObservableList<XYChart.Series<X, Y>> series(int count,
            IntFunction<List<XYChart.Data<X, Y>>> data) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> new XYChart.Series<>("Series " + i, FXCollections.observableArrayList(data.apply(i))))
                .collect(Collectors.toCollection(FXCollections::observableArrayList));
    }
}
