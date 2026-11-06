package tools.maran.shadfx;

/// The corners of the controls.
///
/// @author Marius Hanl
public enum Corners {

    /// Rounded corners.
    ROUNDED("corners/rounded.css", "styles/rounded.css"),
    /// Sharp corners.
    SHARP("corners/sharp.css", null);

    final String stylesheet;
    final String styles;

    Corners(String stylesheet, String styles) {
        this.stylesheet = stylesheet;
        this.styles = styles;
    }
}
