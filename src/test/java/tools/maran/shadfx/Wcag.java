package tools.maran.shadfx;

import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

/// The WCAG 2.2 contrast ratio and the assertions of its AA minimums.
///
/// @author Marius Hanl
public final class Wcag {

    private Wcag() {
    }

    /// Asserts the WCAG 2.2 AA contrast for text: 4.5:1.
    public static void assertReadable(Paint text, Paint background) {
        assertContrast(4.5, text, background);
    }

    /// Asserts the WCAG 2.2 AA contrast for graphics like marks, arrows, borders of inputs and the focus ring: 3:1.
    public static void assertVisible(Paint graphic, Paint background) {
        assertContrast(3, graphic, background);
    }

    /// Asserts 3:1 for a fill or its edge, which is only needed where the fill is too close to the background.
    public static void assertVisible(Paint fill, Paint edge, Paint background) {
        Paint shown = contrast((Color) fill, (Color) background) >= contrast((Color) edge, (Color) background)
                ? fill : edge;
        assertVisible(shown, background);
    }

    public static void assertContrast(double minimum, Paint foreground, Paint background) {
        double contrast = contrast((Color) foreground, (Color) background);
        assertTrue(contrast >= minimum,
                () -> "%s on %s is %.2f:1, below %.1f:1".formatted(foreground, background, contrast, minimum));
    }

    public static double contrast(Color a, Color b) {
        double lighter = Math.max(luminance(a), luminance(b));
        double darker = Math.min(luminance(a), luminance(b));
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double luminance(Color color) {
        return 0.2126 * linear(color.getRed()) + 0.7152 * linear(color.getGreen()) + 0.0722 * linear(color.getBlue());
    }

    private static double linear(double channel) {
        return channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }
}
