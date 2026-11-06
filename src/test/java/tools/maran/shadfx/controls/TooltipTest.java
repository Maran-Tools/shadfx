package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static tools.maran.shadfx.Wcag.assertReadable;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.Styles;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the tooltip.
///
/// @author Marius Hanl
class TooltipTest extends ThemedBaseTest {

    @DisplayName("A tooltip has the inverted colors and the regular font, and is persistent")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTooltipIsInvertedAndPersistent(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Tooltip tooltip = new Tooltip("Tooltip");
            Label graphic = new Label("Graphic");
            List<Label> colorClasses = List.of(styled(new Label("Primary"), Styles.PRIMARY),
                    styled(new Label("Muted"), Styles.MUTED), styled(new Label("Destructive"), Styles.DESTRUCTIVE));
            VBox content = new VBox(graphic);
            content.getChildren().addAll(colorClasses);
            tooltip.setGraphic(content);
            // A ghost button, as a tooltip takes the colors and the font of its owner
            Button owner = styled(new Button("Owner"), Styles.GHOST, Styles.BOLD);
            Stage stage = stage(scheme, owner);
            tooltip.show(owner, 0, 0);
            Label label = (Label) popupRoot(stage).lookupAll(".tooltip").stream()
                    .filter(Label.class::isInstance)
                    .findFirst()
                    .orElseThrow();

            assertEquals(colors.foreground(), fill(label));
            assertEquals(colors.background(), label.getTextFill());
            assertNull(label.getEffect());
            assertReadable(graphic.getTextFill(), fill(label));
            for (Label colorClass : colorClasses) {
                assertReadable(colorClass.getTextFill(), fill(label));
            }
            // Not the font weight of its owner
            assertEquals("Regular", label.getFont().getStyle());
            // Persistent for WCAG 1.4.13, Escape dismisses it
            assertEquals(Duration.INDEFINITE, tooltip.getShowDuration());
            assertEquals(Duration.millis(100), tooltip.getShowDelay());
            assertEquals(Duration.millis(100), tooltip.getHideDelay());
        });
    }
}
