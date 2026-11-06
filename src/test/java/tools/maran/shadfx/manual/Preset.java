package tools.maran.shadfx.manual;

import java.util.function.Supplier;

import javafx.application.Platform;
import javafx.scene.paint.Color;

import tools.maran.shadfx.Palette;

/// The palettes the sampler offers, and Modena to compare with.
///
/// @author Marius Hanl
enum Preset {

    DEFAULT("Default", Palette::of),
    // The accent, background and foreground of the OS, which follow its changes
    PREFERENCES("Preferences (OS)", () -> Palette.of(Platform.getPreferences())),
    MARAN("Maran", () -> Palette.of(Color.web("#067e6b"))),
    NORD("Nord", () -> Palette.of(Color.web("#5e81ac"), Color.web("#88c0d0"))
            .withDestructive(Color.web("#bf616a"))
            .withBackground(Color.web("#eceff4"), Color.web("#2e3440"))
            .withForeground(Color.web("#2e3440"), Color.web("#eceff4"))),
    CATPPUCCIN("Catppuccin", () -> Palette.of(Color.web("#8839ef"), Color.web("#cba6f7"))
            .withDestructive(Color.web("#d20f39"), Color.web("#f38ba8"))
            .withBackground(Color.web("#eff1f5"), Color.web("#1e1e2e"))
            .withForeground(Color.web("#4c4f69"), Color.web("#cdd6f4"))),
    // The accent of links, focus and selection, the primary button of GitHub is green
    PRIMER("Primer", () -> Palette.of(Color.web("#0969da"), Color.web("#1f6feb"))
            .withDestructive(Color.web("#cf222e"), Color.web("#da3633"))
            .withBackground(Color.web("#ffffff"), Color.web("#0d1117"))
            .withForeground(Color.web("#1f2328"), Color.web("#f0f6fc"))),
    // base02 and base2 as foreground, as base00 and base0 are below the 6:1 of Palette.checked()
    SOLARIZED("Solarized", () -> Palette.of(Color.web("#268bd2"))
            .withDestructive(Color.web("#dc322f"))
            .withBackground(Color.web("#fdf6e3"), Color.web("#002b36"))
            .withForeground(Color.web("#073642"), Color.web("#eee8d5"))),
    // Alucard in light
    DRACULA("Dracula", () -> Palette.of(Color.web("#644ac9"), Color.web("#bd93f9"))
            .withDestructive(Color.web("#cb3a2a"), Color.web("#ff5555"))
            .withBackground(Color.web("#fffbeb"), Color.web("#282a36"))
            .withForeground(Color.web("#1f1f1f"), Color.web("#f8f8f2"))),
    // Primaries below 3:1 on the background, Tailwind yellow-400 and blue-900, so their edges move to 3:1
    LOW_CONTRAST("Low contrast", () -> Palette.of(Color.web("#facc15"), Color.web("#1e3a8a"))),
    // Without the theme, the default of JavaFX to compare with
    MODENA("Modena (JavaFX)", () -> null);

    private final String name;
    private final Supplier<Palette> palette;

    Preset(String name, Supplier<Palette> palette) {
        this.name = name;
        this.palette = palette;
    }

    /// A new palette of the preset, `null` for Modena.
    Palette palette() {
        return palette.get();
    }

    @Override
    public String toString() {
        return name;
    }
}
