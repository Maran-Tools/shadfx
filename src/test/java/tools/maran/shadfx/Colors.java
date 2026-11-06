package tools.maran.shadfx;

import javafx.application.ColorScheme;
import javafx.scene.paint.Color;

/// The colors of the default theme in a color scheme.
///
/// @author Marius Hanl
public enum Colors {

    LIGHT,
    DARK;

    public static Colors of(ColorScheme scheme) {
        return scheme == ColorScheme.LIGHT ? LIGHT : DARK;
    }

    public Color background() {
        return color("#ffffff", "#0a0a0a");
    }

    public Color muted() {
        return color("#f5f5f5", "#262626");
    }

    public Color mutedHover() {
        return color("#e5e5e5", "#313131");
    }

    public Color mutedArmed() {
        return color("#d8d8d8", "#393939");
    }

    public Color card() {
        return color("#ffffff", "#171717");
    }

    public Color stripe() {
        return color("#fafafa", "#181818");
    }

    public Color foreground() {
        return color("#0a0a0a", "#fafafa");
    }

    public Color mutedForeground() {
        return color("#5c5c5c", "#a5a5a5");
    }

    public Color border() {
        return color("#e5e5e5", "#232323");
    }

    public Color outline() {
        return color("#0a0a0a1b", "#fafafa26");
    }

    public Color outlineFill() {
        return color("#ffffff", "#151515");
    }

    public Color outlineHover() {
        return color("#eeeeee", "#232323");
    }

    public Color outlineArmed() {
        return color("#e1e1e1", "#2c2c2c");
    }

    public Color input() {
        return color("#8c8c8c", "#707070");
    }

    public Color primary() {
        return color("#171717", "#e5e5e5");
    }

    public Color primaryHover() {
        return color("#3a3a3a", "#c4c4c4");
    }

    public Color primaryArmed() {
        return color("#5d5d5d", "#a3a3a3");
    }

    /// The primary in the default palette, as it is readable on the muted fills.
    public Color primaryText() {
        return primary();
    }

    /// The primary, which has 3:1 on the surfaces itself.
    public Color primaryEdge() {
        return primary();
    }

    public Color primaryForeground() {
        return color("#ffffff", "#171717");
    }

    public Color destructive() {
        return color("#e7000b", "#9d4042");
    }

    public Color destructiveHover() {
        return color("#c40009", "#873839");
    }

    public Color destructiveArmed() {
        return color("#a20008", "#713031");
    }

    /// White in both schemes, the text on the destructive fill.
    public Color destructiveForeground() {
        return Color.WHITE;
    }

    public Color destructiveText() {
        return color("#bb020b", "#fe7b7d");
    }

    /// The same in both schemes.
    public Color ring() {
        return Color.web("#737373");
    }

    private Color color(String light, String dark) {
        return Color.web(this == LIGHT ? light : dark);
    }
}
