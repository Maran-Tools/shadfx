package tools.maran.shadfx;

import java.util.Locale;
import java.util.Objects;

import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.scene.paint.Color;

/// The colors of the theme in the light and the dark color scheme: a primary, a destructive, a background and a
/// foreground color each.
///
/// The theme derives all other colors from them, e.g. hover and pressed states, borders and the text on fills.
/// [#of()] has the neutral colors of shadcn/ui.
///
/// ```java
/// Palette.of(Color.TEAL, Color.LIGHTSEAGREEN).withDestructive(Color.CRIMSON);
/// ```
///
/// The colors must be opaque. The derived colors meet WCAG AA when the foreground has at least 6:1 on the background.
///
/// Use `checked()` to check a palette. It throws an `IllegalArgumentException` if the palette does not meet WCAG AA.
///
/// @author Marius Hanl
public final class Palette {

    /// The minimum contrast (WCAG) of the foreground on the background.
    /// Below it, the derived colors cannot meet WCAG AA.
    static final double FOREGROUND = 6;

    /// The Tailwind colors.
    private static final Color NEUTRAL_50 = Color.web("#fafafa");
    private static final Color NEUTRAL_200 = Color.web("#e5e5e5");
    private static final Color NEUTRAL_900 = Color.web("#171717");
    private static final Color NEUTRAL_950 = Color.web("#0a0a0a");
    private static final Color RED_400 = Color.web("#ff6467");
    private static final Color RED_600 = Color.web("#e7000b");

    private final Color lightPrimary;
    private final Color darkPrimary;
    private final Color lightBackground;
    private final Color darkBackground;
    private final Color lightForeground;
    private final Color darkForeground;
    private final Color lightDestructive;
    private final Color darkDestructive;

    private Palette(Color lightPrimary, Color darkPrimary, Color lightBackground, Color darkBackground,
            Color lightForeground, Color darkForeground, Color lightDestructive, Color darkDestructive) {
        this.lightPrimary = opaque(lightPrimary, "lightPrimary");
        this.darkPrimary = opaque(darkPrimary, "darkPrimary");
        this.lightBackground = opaque(lightBackground, "lightBackground");
        this.darkBackground = opaque(darkBackground, "darkBackground");
        this.lightForeground = opaque(lightForeground, "lightForeground");
        this.darkForeground = opaque(darkForeground, "darkForeground");
        this.lightDestructive = opaque(lightDestructive, "lightDestructive");
        this.darkDestructive = opaque(darkDestructive, "darkDestructive");
    }

    /// Checks that each foreground has a contrast of at least 6:1 on its background, so the derived colors meet
    /// WCAG AA. Use it for palettes that are not fixed, e.g. chosen by the user.
    ///
    /// ```java
    /// Palette palette = Palette.of(brand).withBackground(background).withForeground(foreground).checked();
    /// ```
    ///
    /// @return this palette
    /// @throws IllegalArgumentException
    ///         if a foreground has a contrast below 6:1 on its background
    public Palette checked() {
        readable(lightForeground, lightBackground, "light");
        readable(darkForeground, darkBackground, "dark");
        return this;
    }

    /// {@return the background color of the dark color scheme}
    public Color darkBackground() {
        return darkBackground;
    }

    /// {@return the destructive color of the dark color scheme}
    public Color darkDestructive() {
        return darkDestructive;
    }

    /// {@return the text color of the dark color scheme}
    public Color darkForeground() {
        return darkForeground;
    }

    /// {@return the primary color of the dark color scheme}
    public Color darkPrimary() {
        return darkPrimary;
    }

    /// {@return the background color of the light color scheme}
    public Color lightBackground() {
        return lightBackground;
    }

    /// {@return the destructive color of the light color scheme}
    public Color lightDestructive() {
        return lightDestructive;
    }

    /// {@return the text color of the light color scheme}
    public Color lightForeground() {
        return lightForeground;
    }

    /// {@return the primary color of the light color scheme}
    public Color lightPrimary() {
        return lightPrimary;
    }

    /// Creates a palette with the default colors of the theme, the neutral colors of shadcn/ui.
    ///
    /// @return the palette
    public static Palette of() {
        return of(NEUTRAL_900, NEUTRAL_200);
    }

    /// Creates a palette with the given primary in both color schemes and the default colors otherwise.
    ///
    /// @param primary
    ///         the primary color of both color schemes
    /// @return the palette
    /// @throws NullPointerException
    ///         if the color is `null`
    /// @throws IllegalArgumentException
    ///         if the color is not opaque
    public static Palette of(Color primary) {
        return of(primary, primary);
    }

    /// Creates a palette with the given primaries and the default colors otherwise.
    ///
    /// @param lightPrimary
    ///         the primary color of the light color scheme
    /// @param darkPrimary
    ///         the primary color of the dark color scheme
    /// @return the palette
    /// @throws NullPointerException
    ///         if a color is `null`
    /// @throws IllegalArgumentException
    ///         if a color is not opaque
    public static Palette of(Color lightPrimary, Color darkPrimary) {
        return new Palette(lightPrimary, darkPrimary, Color.WHITE, NEUTRAL_950, NEUTRAL_950, NEUTRAL_50, RED_600,
                RED_400);
    }

    /// Creates a palette with the colors of the platform: its accent color as the primary in both color schemes, its
    /// background and foreground in its current color scheme. The other color scheme keeps the default background and
    /// foreground. The palette does not follow the preferences, create it again when they change:
    ///
    /// ```java
    /// Platform.Preferences preferences = Platform.getPreferences();
    /// preferences.addListener((InvalidationListener) _ -> scene.getStylesheets()
    ///         .setAll(Theme.of(Palette.of(preferences)).stylesheets()));
    /// ```
    ///
    /// @param preferences
    ///         the preferences of the platform, [Platform#getPreferences()]
    /// @return the palette
    /// @throws NullPointerException
    ///         if the preferences are `null`
    /// @throws IllegalArgumentException
    ///         if a color of the platform is not opaque
    public static Palette of(Platform.Preferences preferences) {
        return of(preferences.getColorScheme(), preferences.getAccentColor(), preferences.getBackgroundColor(),
                preferences.getForegroundColor());
    }

    /// Returns a copy of this palette with the given background color in both color schemes.
    ///
    /// @param background
    ///         the background color of both color schemes
    /// @return a copy of this palette with the given background color
    /// @throws NullPointerException
    ///         if the color is `null`
    /// @throws IllegalArgumentException
    ///         if the color is not opaque
    public Palette withBackground(Color background) {
        return withBackground(background, background);
    }

    /// Returns a copy of this palette with the given background colors. The neutral colors, e.g. `-muted` or `-border`,
    /// derive from the background and the foreground.
    ///
    /// @param lightBackground
    ///         the background color of the light color scheme
    /// @param darkBackground
    ///         the background color of the dark color scheme
    /// @return a copy of this palette with the given background colors
    /// @throws NullPointerException
    ///         if a color is `null`
    /// @throws IllegalArgumentException
    ///         if a color is not opaque
    public Palette withBackground(Color lightBackground, Color darkBackground) {
        return new Palette(lightPrimary, darkPrimary, lightBackground, darkBackground, lightForeground, darkForeground,
                lightDestructive, darkDestructive);
    }

    /// Returns a copy of this palette with the given destructive color in both color schemes.
    ///
    /// @param destructive
    ///         the destructive color of both color schemes
    /// @return a copy of this palette with the given destructive color
    /// @throws NullPointerException
    ///         if the color is `null`
    /// @throws IllegalArgumentException
    ///         if the color is not opaque
    public Palette withDestructive(Color destructive) {
        return withDestructive(destructive, destructive);
    }

    /// Returns a copy of this palette with the given destructive colors.
    ///
    /// @param lightDestructive
    ///         the destructive color of the light color scheme
    /// @param darkDestructive
    ///         the destructive color of the dark color scheme
    /// @return a copy of this palette with the given destructive colors
    /// @throws NullPointerException
    ///         if a color is `null`
    /// @throws IllegalArgumentException
    ///         if a color is not opaque
    public Palette withDestructive(Color lightDestructive, Color darkDestructive) {
        return new Palette(lightPrimary, darkPrimary, lightBackground, darkBackground, lightForeground, darkForeground,
                lightDestructive, darkDestructive);
    }

    /// Returns a copy of this palette with the given text color in both color schemes.
    ///
    /// @param foreground
    ///         the text color of both color schemes
    /// @return a copy of this palette with the given text color
    /// @throws NullPointerException
    ///         if the color is `null`
    /// @throws IllegalArgumentException
    ///         if the color is not opaque
    public Palette withForeground(Color foreground) {
        return withForeground(foreground, foreground);
    }

    /// Returns a copy of this palette with the given text colors. The neutral colors, e.g. `-muted` or `-border`,
    /// derive from the background and the foreground.
    ///
    /// @param lightForeground
    ///         the text color of the light color scheme
    /// @param darkForeground
    ///         the text color of the dark color scheme
    /// @return a copy of this palette with the given text colors
    /// @throws NullPointerException
    ///         if a color is `null`
    /// @throws IllegalArgumentException
    ///         if a color is not opaque
    public Palette withForeground(Color lightForeground, Color darkForeground) {
        return new Palette(lightPrimary, darkPrimary, lightBackground, darkBackground, lightForeground, darkForeground,
                lightDestructive, darkDestructive);
    }

    /// Returns a copy of this palette with the given primary color in both color schemes.
    ///
    /// @param primary
    ///         the primary color of both color schemes
    /// @return a copy of this palette with the given primary color
    /// @throws NullPointerException
    ///         if the color is `null`
    /// @throws IllegalArgumentException
    ///         if the color is not opaque
    public Palette withPrimary(Color primary) {
        return withPrimary(primary, primary);
    }

    /// Returns a copy of this palette with the given primary colors.
    ///
    /// @param lightPrimary
    ///         the primary color of the light color scheme
    /// @param darkPrimary
    ///         the primary color of the dark color scheme
    /// @return a copy of this palette with the given primary colors
    /// @throws NullPointerException
    ///         if a color is `null`
    /// @throws IllegalArgumentException
    ///         if a color is not opaque
    public Palette withPrimary(Color lightPrimary, Color darkPrimary) {
        return new Palette(lightPrimary, darkPrimary, lightBackground, darkBackground, lightForeground, darkForeground,
                lightDestructive, darkDestructive);
    }

    /// The accent as the primary in both color schemes, the background and foreground in the given one.
    static Palette of(ColorScheme scheme, Color accent, Color background, Color foreground) {
        Palette palette = of(accent);
        if (scheme == ColorScheme.DARK) {
            return palette.withBackground(palette.lightBackground, background)
                    .withForeground(palette.lightForeground, foreground);
        }
        return palette.withBackground(background, palette.darkBackground)
                .withForeground(foreground, palette.darkForeground);
    }

    /// Returns the colors of this palette as `data` URL stylesheet, added after `theme.css`.
    String stylesheet() {
        return Theme.dataUrl(DerivedColors.light(lightPrimary, lightDestructive, lightBackground, lightForeground)
                + DerivedColors.dark(darkPrimary, darkDestructive, darkBackground, darkForeground));
    }

    private static Color opaque(Color color, String name) {
        if (!Objects.requireNonNull(color, name).isOpaque()) {
            throw new IllegalArgumentException(name + " is not opaque: " + color);
        }
        return color;
    }

    private static void readable(Color foreground, Color background, String scheme) {
        double contrast = DerivedColors.contrast(foreground, background);
        if (contrast < FOREGROUND) {
            throw new IllegalArgumentException(String.format(Locale.ROOT,
                    "The %s foreground %s has a contrast of %.2f:1 on the background %s, at least %.0f:1 is needed",
                    scheme, DerivedColors.css(foreground), contrast, DerivedColors.css(background), FOREGROUND));
        }
    }
}
