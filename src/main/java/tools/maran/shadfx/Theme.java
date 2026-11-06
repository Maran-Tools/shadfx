package tools.maran.shadfx;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/// The shadcn/ui look for all JavaFX controls, as stylesheets on top of Modena. A theme is immutable, each `with*`
/// method returns a changed copy.
///
/// ```java
/// scene.getStylesheets().setAll(Theme.of(Palette.of(Color.ROYALBLUE))
///         .withCorners(Corners.SHARP)
///         .stylesheets(App.class.getResource("app.css").toExternalForm()));
/// // Or the colors of the OS
/// scene.getStylesheets().setAll(Theme.of(Palette.of(Platform.getPreferences())).stylesheets());
/// ```
///
/// By default, it has rounded corners, shadows on popups and the card, the default spacing, the font size of the
/// platform and the utility classes of [Styles]. The application's own stylesheets come last and override the theme,
/// also its colors.
///
/// @author Marius Hanl
public final class Theme {

    private final Palette palette;
    private final Corners corners;
    private final Spacing spacing;
    private final boolean effects;
    private final boolean utilities;
    /// `0` for the font size of the platform.
    private final double fontSize;

    private Theme(Palette palette, Corners corners, Spacing spacing, boolean effects, boolean utilities,
            double fontSize) {
        this.palette = Objects.requireNonNull(palette, "palette");
        this.corners = Objects.requireNonNull(corners, "corners");
        this.spacing = Objects.requireNonNull(spacing, "spacing");
        this.effects = effects;
        this.utilities = utilities;
        this.fontSize = fontSize;
    }

    /// Returns the theme with the colors of the given palette, rounded corners, the effects, the default spacing, the
    /// font size of the platform and the style classes of [Styles].
    ///
    /// @param palette
    ///         the colors, [Palette#of()] for the neutral colors of shadcn/ui
    /// @return the theme
    /// @throws NullPointerException
    ///         if the palette is `null`
    public static Theme of(Palette palette) {
        return new Theme(palette, Corners.ROUNDED, Spacing.DEFAULT, true, true, 0);
    }

    /// Returns the stylesheet URLs in the order they must be applied, the application's own last.
    ///
    /// @param own
    ///         the URLs of the application's own stylesheets, added last to override the theme
    /// @return the stylesheet URLs, e.g. for [javafx.scene.Scene#getStylesheets()]
    /// @throws NullPointerException
    ///         if a URL is `null`
    public List<String> stylesheets(String... own) {
        List<String> stylesheets = new ArrayList<>();
        if (fontSize > 0) {
            stylesheets.add(dataUrl(format(".root { -fx-font-size: %spx; }", fontSize)));
        }
        stylesheets.addAll(List.of(url("theme.css"), palette.stylesheet(), url(corners.stylesheet)));
        if (effects) {
            stylesheets.add(url("effects.css"));
        }
        if (utilities) {
            stylesheets.add(url("styles/styles.css"));
            if (corners.styles != null) {
                stylesheets.add(url(corners.styles));
            }
            if (effects) {
                stylesheets.add(url("styles/effects.css"));
            }
            stylesheets.add(dataUrl(spacing.css()));
        }
        stylesheets.addAll(List.of(own));
        return List.copyOf(stylesheets);
    }

    /// Returns a copy of this theme with the given corners.
    ///
    /// @param corners
    ///         the corners of the controls
    /// @return a copy of this theme with the given corners
    /// @throws NullPointerException
    ///         if the corners are `null`
    public Theme withCorners(Corners corners) {
        return new Theme(palette, corners, spacing, effects, utilities, fontSize);
    }

    /// Returns a copy of this theme with or without the effects: the shadows of the popups and the card.
    ///
    /// @param effects
    ///         whether the stylesheets of the effects are included
    /// @return a copy of this theme with or without the effects
    public Theme withEffects(boolean effects) {
        return new Theme(palette, corners, spacing, effects, utilities, fontSize);
    }

    /// Returns a copy of this theme with the given font size, which the sizes of the controls and classes in `em`
    /// follow.
    ///
    /// @param fontSize
    ///         the font size of the scene in px, 1 to 100
    /// @return a copy of this theme with the given font size
    /// @throws IllegalArgumentException
    ///         if the font size is not 1 to 100
    public Theme withFontSize(double fontSize) {
        if (!(fontSize >= 1 && fontSize <= 100)) {
            throw new IllegalArgumentException("The font size is not 1 to 100: " + fontSize);
        }
        return new Theme(palette, corners, spacing, effects, utilities, fontSize);
    }

    /// Returns a copy of this theme with the colors of the given palette.
    ///
    /// @param palette
    ///         the colors
    /// @return a copy of this theme with the given palette
    /// @throws NullPointerException
    ///         if the palette is `null`
    public Theme withPalette(Palette palette) {
        return new Theme(palette, corners, spacing, effects, utilities, fontSize);
    }

    /// Returns a copy of this theme with the given spacing of the padding and gap classes and the card. Without the
    /// utility classes it has no effect.
    ///
    /// @param spacing
    ///         the spacing preset of the style classes
    /// @return a copy of this theme with the given spacing
    /// @throws NullPointerException
    ///         if the spacing is `null`
    public Theme withSpacing(Spacing spacing) {
        return new Theme(palette, corners, spacing, effects, utilities, fontSize);
    }

    /// Returns a copy of this theme with or without the utility classes of [Styles], so that they do not style the
    /// classes of the application with the same name.
    ///
    /// @param utilities
    ///         whether the stylesheets of the utility classes are included
    /// @return a copy of this theme with or without the utility classes
    public Theme withUtilities(boolean utilities) {
        return new Theme(palette, corners, spacing, effects, utilities, fontSize);
    }

    static String dataUrl(String css) {
        return "data:text/css;base64," + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
    }

    private static String url(String resource) {
        return Theme.class.getResource(resource).toExternalForm();
    }

    private static String format(String format, Object... args) {
        return String.format(Locale.ROOT, format, args);
    }
}
