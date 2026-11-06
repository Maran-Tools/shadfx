package tools.maran.shadfx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import javafx.application.ColorScheme;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/// Tests the mapping of the colors of Modena, which libraries and CSS copied from Modena use, to the theme colors.
///
/// @author Marius Hanl
class ModenaCompatibilityTest extends ThemedBaseTest {

    @DisplayName("The colors of Modena are mapped to the theme colors")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testModenaColorsAreMappedToTheThemeColors(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Region region = new Region();
            region.setStyle("-fx-background-color: -fx-base, -fx-control-inner-background, -fx-box-border,"
                    + " -fx-text-box-border, -fx-text-base-color, -fx-focused-text-base-color, -fx-text-inner-color,"
                    + " -fx-mark-color, -fx-selection-bar, -fx-selection-bar-non-focused, -fx-selection-bar-text,"
                    + " -fx-accent, -fx-focus-color, -fx-faint-focus-color;");
            Region text = new Region();
            text.setStyle("-fx-background-color: -fx-light-text-color, -fx-dark-text-color;");
            render(scheme, new StackPane(region, text));

            assertEquals(List.of(colors.background(), colors.background(), colors.border(), colors.input(),
                    colors.foreground(), colors.primaryForeground(), colors.foreground(), colors.foreground(),
                    colors.primary(), colors.mutedArmed(), colors.primaryForeground(), colors.primary(),
                    colors.ring(), Color.TRANSPARENT), fills(region));
            // The lighter and the darker of foreground and background, for the ladders of libraries
            assertEquals(scheme == ColorScheme.LIGHT ? List.of(colors.background(), colors.foreground())
                    : List.of(colors.foreground(), colors.background()), fills(text));
        });
    }

    /// The colors of Modena that libraries use, e.g. in CSS copied from Modena, are the ones of the theme.
    @DisplayName("The other colors of Modena are mapped and its bevel is flat")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testModenaRecipeIsAFlatOutlineControl(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Region region = new Region();
            region.setStyle("-fx-background-color: -fx-mid-text-color, -fx-default-button, -fx-cell-focus-inner-border,"
                    + " -fx-cell-hover-color, -fx-mark-highlight-color, -fx-focused-mark-color,"
                    + " -fx-table-cell-border-color, -fx-page-bullet-border, -fx-page-indicator-hover-border;");
            String recipe = "-fx-background-color: -fx-shadow-highlight-color, -fx-outer-border, -fx-inner-border,"
                    + " -fx-body-color, -fx-inner-border-horizontal, -fx-inner-border-bottomup,"
                    + " -fx-body-color-bottomup, -fx-body-color-to-right;";
            Region control = new Region();
            control.setStyle("-fx-color: -fx-base;" + recipe);
            Region hover = new Region();
            hover.setStyle("-fx-color: -fx-hover-base;" + recipe);
            Region pressed = new Region();
            pressed.setStyle("-fx-color: -fx-pressed-base;" + recipe);
            render(scheme, new StackPane(region, control, hover, pressed));

            assertEquals(List.of(colors.foreground(), colors.primary(), colors.ring(), colors.mutedHover(),
                    Color.TRANSPARENT, colors.primaryForeground(), colors.border(), colors.input(),
                    colors.primaryHover()), fills(region));
            assertEquals(recipe(colors, colors.background()), fills(control));
            assertEquals(recipe(colors, colors.outlineHover()), fills(hover));
            assertEquals(recipe(colors, colors.outlineArmed()), fills(pressed));
        });
    }

    /// Like the text, so a mark like the arrow of a library control stays visible on a fill.
    @DisplayName("The marks of Modena take the text color of their fill")
    @Test
    void testMarksTakeTheTextColorOfTheirFill() {
        runOnFxThread(() -> {
            Region mark = probe("-fx-mark-color");
            Button button = new Button("Default", mark);
            button.setDefaultButton(true);
            render(ColorScheme.DARK, new StackPane(button));

            assertEquals(Colors.DARK.primaryForeground(), fill(mark));
        });
    }

    /// Libraries use the colors of Modena, which the theme sets instead of leaving them derived from `-fx-base`.
    @DisplayName("Every color Modena sets on the root is set by the theme")
    @Test
    void testEveryModenaColorIsSet() {
        Set<String> colors = Css.rootProperties(Css.modena());
        // The properties of the root itself
        colors.removeAll(Set.of("-fx-background-color", "-fx-background-insets", "-fx-background-radius",
                "-fx-padding"));

        // The theme and the palette
        Theme.of(Palette.of()).stylesheets().subList(0, 2)
                .forEach(url -> colors.removeAll(Css.rootProperties(Css.load(url))));
        assertEquals(Set.of(), colors);
    }

    private static List<Paint> recipe(Colors colors, Color fill) {
        return List.of(Color.TRANSPARENT, colors.outline(), fill, fill, fill, fill, fill, fill);
    }
}
