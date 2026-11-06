package tools.maran.shadfx;

import java.util.Locale;

/// The spacing preset of the style classes: the padding and gap classes and the padding of the `card`.
///
/// @author Marius Hanl
public enum Spacing {

    /// Half the padding and gaps.
    COMPACT(0.5),
    /// 0.25em per step, like Tailwind.
    DEFAULT(1),
    /// One and a half times the padding and gaps.
    SPACIOUS(1.5);

    private final double scale;

    Spacing(double scale) {
        this.scale = scale;
    }

    /// The card before the padding classes, which override it.
    String css() {
        StringBuilder css = new StringBuilder(format(".card { -fx-padding: %sem; }\n", 1.5 * scale));
        for (int step = 0; step <= 8; step++) {
            css.append(format(".p-%s { -fx-padding: %sem; }\n", step, step * 0.25 * scale));
            double gap = step * 0.25 * scale;
            css.append(format(".gap-%s { -fx-spacing: %sem; -fx-hgap: %sem; -fx-vgap: %sem; }\n", step, gap, gap, gap));
        }
        return css.toString();
    }

    private static String format(String format, Object... args) {
        return String.format(Locale.ROOT, format, args);
    }
}
