package tools.maran.shadfx;

import static tools.maran.shadfx.Palette.FOREGROUND;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javafx.scene.paint.Color;

/// The looked-up colors that a color scheme of the [Palette] derives from its primary, destructive, background and
/// foreground color.
///
/// @author Marius Hanl
final class DerivedColors {

    /// The minimum contrast (WCAG) of the hover and pressed state to the fill.
    static final double HOVER = 1.15;
    static final double ARMED = 1.3;

    /// The minimum contrast (WCAG) of text and of non-text, e.g. borders, for WCAG AA.
    private static final double TEXT = 4.5;
    private static final double NON_TEXT = 3;

    /// The minimum contrast (WCAG) of a color to the background to show states in it.
    private static final double DISTINCT = 1.5;

    private static final Steps LIGHT = new Steps(0.041, 0, 0.106, 0.106, 0, 0.47, 0.571, 0.416, 0);
    private static final Steps DARK = new Steps(0.117, 0.054, 0.104, 0.15, 0.045, 0.425, 0.4375, 0.371, 0.4);

    /// The neutral surfaces that text is on.
    private static final List<String> SURFACES = List.of("-background", "-card", "-stripe", "-outline-fill", "-muted",
            "-muted-hover", "-muted-armed");

    /// The chart colors of shadcn/ui, another Tailwind color where one is below 3:1, and Tailwind colors for the rest.
    private static final List<Color> LIGHT_CHART = colors("#f54900", "#009689", "#104e64", "#a65f00", "#e17100",
            "#7f22fe", "#e60076", "#155dfc");
    private static final List<Color> DARK_CHART = colors("#155dfc", "#00bc7d", "#fe9a00", "#ad46ff", "#ff2056",
            "#00d3f2", "#9ae600", "#ed6aff");

    private DerivedColors() {
    }

    static double contrast(Color a, Color b) {
        double la = luminance(a);
        double lb = luminance(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }

    /// `#rrggbb`, or `#rrggbbaa` if translucent.
    static String css(Color color) {
        String hex = color.toString().substring(2);
        return "#" + (color.isOpaque() ? hex.substring(0, 6) : hex);
    }

    /// The looked-up colors of the dark color scheme.
    static String dark(Color primary, Color destructive, Color bg, Color fg) {
        return scheme("dark", primary, destructive, bg, fg, DARK, DARK_CHART);
    }

    /// The looked-up colors of the light color scheme.
    static String light(Color primary, Color destructive, Color bg, Color fg) {
        return scheme("light", primary, destructive, bg, fg, LIGHT, LIGHT_CHART);
    }

    /// A colored fill with its states and the text on it, and the color as text.
    private static void accent(SequencedMap<String, Color> colors, String name, Color fill, Color text, Color bg) {
        List<Color> states = states(fill, bg, colors.get("-input"));
        colors.put(name, fill);
        colors.put(name + "-hover", states.getFirst());
        colors.put(name + "-armed", states.getLast());
        colors.put(name + "-foreground", textOn(fill));
        colors.put(name + "-text", text);
    }

    private static boolean apart(Color state, Color color, Color replaced, double ratio) {
        return contrast(state, color) >= ratio && contrast(state, replaced) >= ratio;
    }

    /// Black or white, whichever has the higher contrast (WCAG) to the color.
    private static Color awayFrom(Color color) {
        return contrast(color, Color.BLACK) > contrast(color, Color.WHITE) ? Color.BLACK : Color.WHITE;
    }

    /// The chart colors with 3:1 on the background and the card, and the translucent ones of Modena.
    private static void chart(SequencedMap<String, Color> colors, List<Color> chart, Color fg) {
        for (int i = 1; i <= chart.size(); i++) {
            Color color = contrasting(contrasting(chart.get(i - 1), List.of(colors.get("-background")), fg, NON_TEXT),
                    List.of(colors.get("-card")), fg, NON_TEXT);
            colors.put("-chart-" + i, color);
            colors.put("CHART_COLOR_" + i + "_TRANS_20", color.deriveColor(0, 1, 1, 0.2));
            colors.put("CHART_COLOR_" + i + "_TRANS_70", color.deriveColor(0, 1, 1, 0.7));
        }
    }

    private static List<Color> colors(String... colors) {
        return Stream.of(colors).map(Color::web).toList();
    }

    private static List<Color> concat(List<Color> surfaces, List<Color> states) {
        return Stream.concat(surfaces.stream(), states.stream()).toList();
    }

    /// The color moved toward the target until it has the given contrast (WCAG) to each of the other colors.
    private static Color contrasting(Color color, List<Color> others, Color target, double ratio) {
        Color moved = color;
        for (int step = 1; !contrasts(moved, others, ratio) && step <= 20; step++) {
            moved = color.interpolate(target, step / 20.0);
        }
        return moved;
    }

    private static boolean contrasts(Color color, List<Color> surfaces, double ratio) {
        return surfaces.stream().allMatch(surface -> contrast(color, surface) >= ratio);
    }

    /// The hover and pressed state of a colored fill toward the target, the hover not further from it than pressed.
    private static List<Color> hoverAndArmed(Color color, Color target, Color text, Color replaced) {
        Color hover = state(color, target, text, replaced, 0.15, HOVER);
        Color armed = state(color, target, text, replaced, 0.3, ARMED);
        if (contrast(hover, color) > contrast(armed, color)) {
            hover = stateToward(color, target, text, replaced, HOVER);
        }
        return List.of(hover, armed);
    }

    /// The channel is rounded to 8 bits first, as written to the stylesheet.
    private static double linear(double channel) {
        double rounded = Math.round(channel * 255) / 255.0;
        return rounded <= 0.04045 ? rounded / 12.92 : Math.pow((rounded + 0.055) / 1.055, 2.4);
    }

    private static double luminance(Color color) {
        return 0.2126 * linear(color.getRed()) + 0.7152 * linear(color.getGreen()) + 0.0722 * linear(color.getBlue());
    }

    /// The step between background and foreground, moved back until the foreground has [Palette#FOREGROUND] on it.
    /// This leaves room for a pressed state of [#ARMED] that keeps the text readable.
    private static Color neutralFill(Color bg, Color fg, double step) {
        return contrasting(bg.interpolate(fg, step), List.of(fg), bg, FOREGROUND);
    }

    /// The neutral colors at the [Steps] between background and foreground. Text moves toward the foreground where
    /// needed for WCAG AA on the [#SURFACES], input borders and the ring on those without the states of `-muted`, the
    /// ring also on the border it replaces.
    ///
    /// As in shadcn/ui, the outline is the translucent foreground and the dark card is lighter than the background.
    /// The stripe of the odd rows is halfway to `-muted`.
    ///
    /// The states of the neutral fills move toward the foreground, or away from it where the muted text on them would
    /// come too close to the foreground and there is room, e.g. on a mid-tone background.
    /// They are also apart from the background, which they replace on a ghost button or a link.
    private static SequencedMap<String, Color> neutrals(Color bg, Color fg, Steps steps) {
        Color muted = neutralFill(bg, fg, steps.muted());
        Color outlineFill = neutralFill(bg, fg, steps.outlineFill());
        // Not further from the background than -muted, on which the text colors are readable
        Color card = bg.interpolate(fg, steps.card());
        if (contrast(card, bg) > contrast(muted, bg)) {
            card = muted;
        }
        Color stripe = bg.interpolate(muted, 0.5);
        Color mutedText = fg.interpolate(bg, steps.mutedForeground());
        Color stateTarget = fg;
        List<Color> mutedStates = stateLayers(muted, stateTarget, fg, bg);
        List<Color> surfaces = List.of(bg, card, stripe, outlineFill, muted);
        Color mutedForeground = contrasting(mutedText, concat(surfaces, mutedStates), fg, TEXT);
        if (contrast(mutedForeground, fg) < HOVER) {
            Color awayFromFg = awayFrom(fg);
            List<Color> awayStates = stateLayers(muted, awayFromFg, fg, bg);
            if (apart(awayStates.getLast(), muted, bg, ARMED)) {
                stateTarget = awayFromFg;
                mutedStates = awayStates;
                mutedForeground = contrasting(mutedText, concat(surfaces, mutedStates), fg, TEXT);
            }
        }
        List<Color> outlineStates = stateLayers(outlineFill, stateTarget, fg, bg);
        Color border = bg.interpolate(fg, steps.border());
        SequencedMap<String, Color> colors = new LinkedHashMap<>();
        colors.put("-background", bg);
        colors.put("-foreground", fg);
        colors.put("-muted", muted);
        colors.put("-muted-hover", mutedStates.getFirst());
        colors.put("-muted-armed", mutedStates.getLast());
        colors.put("-muted-foreground", mutedForeground);
        colors.put("-card", card);
        colors.put("-stripe", stripe);
        colors.put("-border", border);
        colors.put("-outline", Color.color(fg.getRed(), fg.getGreen(), fg.getBlue(), steps.outline()));
        colors.put("-outline-fill", outlineFill);
        colors.put("-outline-hover", outlineStates.getFirst());
        colors.put("-outline-armed", outlineStates.getLast());
        colors.put("-input", contrasting(bg.interpolate(fg, steps.input()), surfaces, fg, NON_TEXT));
        colors.put("-ring",
                contrasting(contrasting(bg.interpolate(fg, steps.ring()), surfaces, fg, NON_TEXT), List.of(border), fg,
                        NON_TEXT));

        boolean darkText = luminance(fg) < luminance(bg);
        colors.put("-fx-light-text-color", darkText ? bg : fg);
        colors.put("-fx-dark-text-color", darkText ? fg : bg);
        return colors;
    }

    /// The looked-up colors of a color scheme.
    private static String scheme(String scheme, Color primary, Color destructive, Color bg, Color fg, Steps steps,
            List<Color> chart) {
        SequencedMap<String, Color> colors = neutrals(bg, fg, steps);
        List<Color> surfaces = SURFACES.stream().map(colors::get).toList();
        accent(colors, "-primary", primary, contrasting(primary, surfaces, fg, TEXT), bg);
        // The edge of a primary fill and the primary as a line.
        // It stays the primary, so the fill looks flat, and only moves where the primary
        // has less than 3:1 on the surfaces, without the states of -muted.
        colors.put("-primary-edge", contrasting(primary, surfaces.subList(0, 5), fg, NON_TEXT));
        accent(colors, "-destructive", destructive.interpolate(bg, steps.destructiveDim()),
                contrasting(destructive, surfaces, fg, TEXT), bg);
        chart(colors, chart, fg);
        return colors.entrySet().stream()
                .map(color -> "        " + color.getKey() + ": " + css(color.getValue()) + ";\n").collect(
                        Collectors.joining("", "@media (prefers-color-scheme: " + scheme + ") {\n    .root {\n",
                                "    }\n}\n"));
    }

    /// The color moved toward the target by the amount, or further until it has the contrast (WCAG) to itself and
    /// to the replaced color.
    private static Color state(Color color, Color target, Color text, Color replaced, double amount, double ratio) {
        Color state = color.interpolate(target, amount);
        return apart(state, color, replaced, ratio) ? state : stateToward(color, target, text, replaced, ratio);
    }

    /// The hover and pressed state of a neutral fill, moved toward the target like Material state layers.
    private static List<Color> stateLayers(Color color, Color target, Color fg, Color bg) {
        return List.of(stateToward(color, target, fg, bg, HOVER), stateToward(color, target, fg, bg, ARMED));
    }

    /// The color moved toward the target until it has the given contrast (WCAG) to itself and to the replaced color,
    /// e.g. the input color of a pagination bullet that turns primary or the background under a ghost button.
    /// It stops before the other color, the text on it or the fill behind it, becomes unreadable.
    private static Color stateToward(Color color, Color target, Color other, Color replaced, double ratio) {
        Color state = color;
        for (int step = 1; !apart(state, color, replaced, ratio) && step <= 1000; step++) {
            Color next = color.interpolate(target, step / 1000.0);
            if (contrast(other, next) < TEXT) {
                break;
            }
            state = next;
        }
        return state;
    }

    /// The hover and pressed state of a colored fill, at least [#HOVER] and [#ARMED] apart from it, and
    /// from the input color where possible. They move toward the background like shadcn/ui. If the color is too close
    /// to the background or the text on the states is unreadable, they move away from the background. Else away from
    /// the text, which keeps it readable.
    private static List<Color> states(Color color, Color bg, Color input) {
        Color text = textOn(color);
        List<Color> targets = List.of(bg, awayFrom(bg), awayFrom(text));
        if (contrast(color, bg) < DISTINCT) {
            targets = targets.subList(1, 3);
        }
        for (Color replaced : List.of(input, color)) {
            for (Color target : targets) {
                List<Color> states = hoverAndArmed(color, target, text, replaced);
                Color hover = states.getFirst();
                Color armed = states.getLast();
                if (contrast(text, hover) >= TEXT && contrast(text, armed) >= TEXT
                        && apart(hover, color, replaced, HOVER) && apart(armed, color, replaced, ARMED)) {
                    return states;
                }
            }
        }
        return hoverAndArmed(color, targets.getLast(), text, color);
    }

    /// White or a very dark tint of the color, whichever has the higher contrast (WCAG) on it.
    /// The tint moves toward black where needed, as on mid-tones neither is readable.
    private static Color textOn(Color color) {
        Color dark = contrasting(color.interpolate(Color.BLACK, 0.9), List.of(color), Color.BLACK, TEXT);
        return contrast(Color.WHITE, color) >= contrast(dark, color) ? Color.WHITE : dark;
    }

    /// The neutral colors as steps from the background toward the foreground. Except the muted text (foreground toward
    /// background), the outline (opacity of the foreground) and the destructive fill (dimmed toward the background).
    private record Steps(double muted, double card, double border, double outline, double outlineFill, double input,
                         double ring, double mutedForeground, double destructiveDim) { }
}
