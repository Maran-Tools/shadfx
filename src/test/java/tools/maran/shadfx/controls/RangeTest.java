package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the range controls: progress bar, progress indicator and slider.
///
/// @author Marius Hanl
class RangeTest extends ThemedBaseTest {

    @DisplayName("A progress bar is the primary with its edge on a muted track")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testProgressBarIsThePrimaryOnMuted(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ProgressBar progressBar = new ProgressBar(0.5);
            render(scheme, progressBar);

            assertEquals(colors.muted(), fill(region(progressBar, ".track")));
            Region bar = region(progressBar, ".bar");
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(bar));
            assertEquals(List.of(Insets.EMPTY, new Insets(1)), insets(bar));
        });
    }

    @DisplayName("An indeterminate progress bar is a gradient to the primary with its edge")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testIndeterminateProgressBarIsAGradientToThePrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ProgressBar progressBar = new ProgressBar();
            render(scheme, new StackPane(progressBar));

            List<Color> ends = fills(region(progressBar, ".bar")).stream()
                    .map(fill -> ((LinearGradient) fill).getStops().getLast().getColor()).toList();
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), ends);
        });
    }

    @DisplayName("A progress indicator is the primary with its edge on the border, its done tick is visible")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testProgressIndicatorIsThePrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            ProgressIndicator progressIndicator = new ProgressIndicator(0.5);
            render(scheme, progressIndicator);

            assertEquals(List.of(colors.border(), colors.background()), fills(region(progressIndicator, ".indicator")));
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(region(progressIndicator, ".progress")));

            ProgressIndicator done = new ProgressIndicator(1);
            render(scheme, done);
            assertVisible(fill(region(done, ".tick")), fill(region(done, ".progress")));
        });
    }

    /// Both use the style class `spinner`.
    @DisplayName("The styles of a Spinner do not apply to the spinner of an indeterminate progress indicator")
    @Test
    void testSpinnerStylesDoNotApplyToTheProgressIndicator() {
        runOnFxThread(() -> {
            ProgressIndicator indicator = new ProgressIndicator();
            Spinner<Integer> spinner = new Spinner<>();
            render(ColorScheme.LIGHT, new HBox(indicator, spinner));

            Region inner = region(indicator, ".spinner");

            assertNull(inner.getBackground());
            assertEquals(Insets.EMPTY, inner.getBorder().getInsets());
            assertEquals(Insets.EMPTY, inner.getPadding());
            assertEquals(1, inner.getOpacity(), EPS);
            assertTrue(spinner.getBorder().getInsets().getTop() > 0);
        });
    }

    @DisplayName("A slider has a visible track and a primary 16 px thumb in its 24 px target")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSliderHasAVisibleTrackAndAPrimaryThumb(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Slider slider = new Slider();
            render(scheme, slider);

            assertEquals(colors.input(), fill(region(slider, ".track")));
            Region thumb = region(slider, ".thumb");
            assertEquals(colors.primary(), fills(thumb).getLast());
            assertVisible(fills(thumb).get(1), colors.background());
            // 16 px in its 24 px target
            assertEquals(List.of(Insets.EMPTY, new Insets(4), new Insets(5)), insets(thumb));
            assertNull(thumb.getEffect());
            state(thumb, "hover");
            assertEquals(colors.primaryHover(), fills(thumb).getLast());
            state(thumb, "pressed");
            assertEquals(colors.primaryArmed(), fills(thumb).getLast());
        });
    }

    @DisplayName("Slider tick labels are smaller than the text")
    @Test
    void testSliderTickLabelsAreSmallerThanTheText() {
        runOnFxThread(() -> {
            Slider slider = new Slider();
            slider.setShowTickLabels(true);
            Label reference = new Label("Reference");
            render(ColorScheme.LIGHT, new HBox(reference, slider));

            // The font size is rounded to a tenth
            assertEquals(reference.getFont().getSize() * 0.833,
                    ((NumberAxis) slider.lookup(".axis")).getTickLabelFont().getSize(), 0.05);
        });
    }
}
