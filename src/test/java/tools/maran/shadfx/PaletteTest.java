package tools.maran.shadfx;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.maran.shadfx.Wcag.assertContrast;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;
import static tools.maran.shadfx.Wcag.contrast;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/// Tests the colors the [Palette] derives for any primary and destructive color, without the toolkit.
///
/// @author Marius Hanl
class PaletteTest {

    /// The design tests compare with [Colors], which must follow the derivation.
    @DisplayName("The colors of the design tests are the ones of the default palette")
    @Test
    void testColorsAreTheDefaultPalette() throws ReflectiveOperationException {
        List<Map<String, Color>> schemes = schemes(Palette.of());
        for (Colors colors : Colors.values()) {
            Map<String, Color> scheme = schemes.get(colors.ordinal());
            for (Method method : Colors.class.getDeclaredMethods()) {
                if (method.getParameterCount() == 0 && method.getReturnType() == Color.class) {
                    String name = "-" + method.getName().replaceAll("([A-Z])", "-$1").toLowerCase(Locale.ROOT);
                    assertEquals(scheme.get(name), method.invoke(colors), colors + " " + name);
                }
            }
        }
    }

    /// Also on a mid-tone background like `#606060` and with a foreground near the minimum contrast, which leaves the
    /// neutral states no room on the default steps of the neutral fills. The last rows are the presets of the sampler.
    @DisplayName("The derived colors meet WCAG AA for any primary and destructive color")
    @ParameterizedTest
    @CsvSource({ "#ffffff, #0a0a0a, #0a0a0a, #fafafa", "#fffbe6, #2b2f36, #3d3d3d, #b0b0b0",
            "#f0f0f0, #000000, #333333, #ffffff", "#ffffff, #000000, #636363, #ffffff",
            "#ffffff, #606060, #0a0a0a, #ffffff", "#ffff00, #0f0f0f, #4d5462, #9b9b9b",
            "#dfd4d4, #dfd4d4, #414a49, #414a49", "#213725, #213725, #bab5dc, #bab5dc",
            "#84dcfb, #84dcfb, #821e1e, #821e1e", "#eceff4, #2e3440, #2e3440, #eceff4",
            "#eff1f5, #1e1e2e, #4c4f69, #cdd6f4", "#ffffff, #0d1117, #1f2328, #f0f6fc",
            "#fdf6e3, #002b36, #073642, #eee8d5", "#fffbeb, #282a36, #1f1f1f, #f8f8f2" })
    void testDerivedColorsMeetWcagAa(String lightBackground, String darkBackground, String lightForeground,
                                     String darkForeground) {
        colors().forEach(color -> {
            Palette palette = Palette.of(color)
                    .withDestructive(color)
                    .withBackground(Color.web(lightBackground), Color.web(darkBackground))
                    .withForeground(Color.web(lightForeground), Color.web(darkForeground))
                    .checked();
            for (Map<String, Color> scheme : schemes(palette)) {
                assertAll(color.toString(), () -> assertDerivedColors(scheme));
            }
        });
    }

    @DisplayName("The white background of the default palette derives the same colors as any other white")
    @Test
    void testDefaultWhiteBackgroundIsAnyWhite() {
        Palette palette = Palette.of(Color.web("#ffd700"));

        assertEquals(schemes(palette.withBackground(Color.web("#ffffff"), Color.web("#0a0a0a"))), schemes(palette));
    }

    @DisplayName("The edge of a primary below 3:1 on the surfaces moves to 3:1")
    @Test
    void testEdgeOfALightPrimaryMovesTo3To1() {
        Map<String, Color> light = schemes(Palette.of(Color.web("#ffd700"))).getFirst();

        assertTrue(contrast(light.get("-primary"), light.get("-background")) < 3);
        for (String surface : List.of("-background", "-muted", "-card", "-stripe", "-outline-fill")) {
            assertVisible(light.get("-primary-edge"), light.get(surface));
        }
    }

    /// For libraries that pick a text with them. A ladder on the brightness swaps them on a saturated background.
    @DisplayName("The light text color of Modena is the lighter of background and foreground, also on saturated ones")
    @Test
    void testLightTextColorIsTheLighterOne() {
        Map<String, Color> dark = schemes(Palette.of().withBackground(Color.WHITE, Color.BLUE)
                .withForeground(Color.BLACK, Color.WHITE)).getLast();

        assertEquals(Color.WHITE, dark.get("-fx-light-text-color"));
        assertEquals(Color.BLUE, dark.get("-fx-dark-text-color"));
    }

    @DisplayName("A foreground below 6:1 on the background is only rejected when checked")
    @Test
    void testLowContrastForegroundIsOnlyRejectedWhenChecked() {
        Palette blackBackground = Palette.of(Color.ROYALBLUE).withBackground(Color.BLACK);
        assertDoesNotThrow(blackBackground::stylesheet);
        assertThrows(IllegalArgumentException.class, blackBackground::checked);
        Palette readable = blackBackground.withForeground(Color.WHITE);
        assertSame(readable, readable.checked());
        // 6.01:1 and 5.92:1 on white
        assertDoesNotThrow(Palette.of(Color.ROYALBLUE).withForeground(Color.web("#636363"), Color.WHITE)::checked);
        assertThrows(IllegalArgumentException.class,
                Palette.of(Color.ROYALBLUE).withForeground(Color.web("#646464"), Color.WHITE)::checked);
        assertThrows(IllegalArgumentException.class,
                Palette.of(Color.ROYALBLUE).withForeground(Color.BLACK, Color.web("#646464"))::checked);
    }

    @DisplayName("A missing color is rejected")
    @Test
    void testNullColorIsRejected() {
        Palette palette = Palette.of();
        assertThrows(NullPointerException.class, () -> Palette.of((Color) null));
        assertThrows(NullPointerException.class, () -> Palette.of((Platform.Preferences) null));
        assertThrows(NullPointerException.class, () -> Palette.of(null, Color.WHITE));
        assertThrows(NullPointerException.class, () -> Palette.of(Color.WHITE, null));
        assertThrows(NullPointerException.class, () -> palette.withPrimary(null));
        assertThrows(NullPointerException.class, () -> palette.withPrimary(Color.WHITE, null));
        assertThrows(NullPointerException.class, () -> palette.withBackground(null));
        assertThrows(NullPointerException.class, () -> palette.withBackground(Color.WHITE, null));
        assertThrows(NullPointerException.class, () -> palette.withForeground(null));
        assertThrows(NullPointerException.class, () -> palette.withForeground(Color.BLACK, null));
        assertThrows(NullPointerException.class, () -> palette.withDestructive(null));
        assertThrows(NullPointerException.class, () -> palette.withDestructive(Color.RED, null));
    }

    @DisplayName("A palette of the preferences has their accent in both schemes, their background and foreground in theirs")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testPaletteOfThePreferences(ColorScheme scheme) {
        Color accent = Color.web("#0078d4");
        Color background = Color.web("#f3f3f3");
        Color foreground = Color.web("#1b1b1b");
        Palette palette = Palette.of(scheme, accent, background, foreground);
        Palette defaults = Palette.of();
        boolean dark = scheme == ColorScheme.DARK;

        assertEquals(List.of(accent, accent), List.of(palette.lightPrimary(), palette.darkPrimary()));
        assertEquals(dark ? defaults.lightBackground() : background, palette.lightBackground());
        assertEquals(dark ? background : defaults.darkBackground(), palette.darkBackground());
        assertEquals(dark ? defaults.lightForeground() : foreground, palette.lightForeground());
        assertEquals(dark ? foreground : defaults.darkForeground(), palette.darkForeground());
    }

    /// Edges only need 3:1, which this primary has on the surfaces of both schemes but not 4.5:1 for text.
    @DisplayName("A primary with 3:1 on the surfaces is its own edge, so its fills are flat")
    @Test
    void testPrimaryWith3To1IsItsOwnEdge() {
        for (Map<String, Color> scheme : schemes(Palette.of(Color.web("#067e6b")))) {
            assertNotEquals(scheme.get("-primary"), scheme.get("-primary-text"));
            assertEquals(scheme.get("-primary"), scheme.get("-primary-edge"));
        }
    }

    @DisplayName("Each color scheme derives its colors from its own primary and destructive color")
    @Test
    void testSchemesDeriveFromTheirOwnColors() {
        Palette palette = Palette.of(Color.web("#ffd700"), Color.web("#1a1a1a"))
                .withDestructive(Color.web("#00a000"), Color.web("#ff00ff"));
        List<Map<String, Color>> schemes = schemes(palette);

        assertEquals(Color.web("#ffd700"), schemes.getFirst().get("-primary"));
        assertEquals(Color.web("#1a1a1a"), schemes.getLast().get("-primary"));
        // The light destructive fill is not dimmed, the dark one is dimmed toward the background
        assertEquals(Color.web("#00a000"), schemes.getFirst().get("-destructive"));
        assertEquals(Color.web("#ff00ff").getHue(), schemes.getLast().get("-destructive").getHue(), 1);
        for (Map<String, Color> scheme : schemes) {
            assertDerivedColors(scheme);
        }
    }

    @DisplayName("The single color methods set both color schemes")
    @Test
    void testSingleColorSetsBothSchemes() {
        Palette palette = Palette.of(Color.RED)
                .withPrimary(Color.TEAL)
                .withBackground(Color.web("#f0f0f0"))
                .withForeground(Color.web("#101010"))
                .withDestructive(Color.CRIMSON);

        assertEquals(List.of(Color.TEAL, Color.TEAL, Color.web("#f0f0f0"), Color.web("#f0f0f0"), Color.web("#101010"),
                        Color.web("#101010"), Color.CRIMSON, Color.CRIMSON),
                List.of(palette.lightPrimary(), palette.darkPrimary(), palette.lightBackground(),
                        palette.darkBackground(), palette.lightForeground(), palette.darkForeground(),
                        palette.lightDestructive(), palette.darkDestructive()));
    }

    @DisplayName("A translucent color is rejected, as its contrast depends on what is behind it")
    @Test
    void testTranslucentColorIsRejected() {
        Color translucent = Color.web("#4169e180");
        Palette palette = Palette.of();
        assertThrows(IllegalArgumentException.class, () -> Palette.of(translucent));
        assertThrows(IllegalArgumentException.class, () -> Palette.of(translucent, Color.WHITE));
        assertThrows(IllegalArgumentException.class, () -> Palette.of(Color.WHITE, translucent));
        assertThrows(IllegalArgumentException.class, () -> palette.withPrimary(translucent));
        assertThrows(IllegalArgumentException.class, () -> palette.withPrimary(Color.WHITE, translucent));
        assertThrows(IllegalArgumentException.class, () -> palette.withBackground(translucent));
        assertThrows(IllegalArgumentException.class, () -> palette.withForeground(translucent));
        assertThrows(IllegalArgumentException.class, () -> palette.withForeground(Color.BLACK, translucent));
        assertThrows(IllegalArgumentException.class, () -> palette.withDestructive(translucent));
        assertThrows(IllegalArgumentException.class, () -> palette.withDestructive(Color.RED, translucent));
    }

    private static void assertDerivedColors(Map<String, Color> colors) {
        for (String fill : List.of("-primary", "-destructive")) {
            for (String state : List.of("", "-hover", "-armed")) {
                assertReadable(colors.get(fill + "-foreground"), colors.get(fill + state));
            }
        }
        for (String fill : List.of("-background", "-muted", "-card", "-stripe", "-muted-hover",
                "-muted-armed", "-outline-fill")) {
            assertReadable(colors.get("-primary-text"), colors.get(fill));
        }
        // A foreground of about 6:1 leaves no room for -muted, so the stripes can only be where it is
        if (!colors.get("-muted").equals(colors.get("-background"))) {
            assertNotEquals(colors.get("-background"), colors.get("-stripe"));
        }
        for (String surface : List.of("-background", "-muted", "-card", "-stripe", "-outline-fill")) {
            assertReadable(colors.get("-destructive-text"), colors.get(surface));
            assertReadable(colors.get("-muted-foreground"), colors.get(surface));
            assertVisible(colors.get("-input"), colors.get(surface));
            assertVisible(colors.get("-primary-edge"), colors.get(surface));
            assertVisible(colors.get("-ring"), colors.get(surface));
        }
        for (String fill : List.of("-background", "-muted", "-card", "-stripe", "-muted-hover",
                "-muted-armed", "-outline-fill", "-outline-hover", "-outline-armed")) {
            assertReadable(colors.get("-foreground"), colors.get(fill));
        }
        // Color classes in a hovered or pressed cell, button or link
        for (String fill : List.of("-muted-hover", "-muted-armed", "-outline-hover", "-outline-armed")) {
            assertReadable(colors.get("-destructive-text"), colors.get(fill));
            assertReadable(colors.get("-muted-foreground"), colors.get(fill));
        }
        // The arrows of combo boxes, choice boxes, spinners, titled panes and the tool bar overflow button
        for (String fill : List.of("-outline-fill", "-outline-hover", "-outline-armed", "-muted-hover",
                "-muted-armed")) {
            assertVisible(colors.get("-muted-foreground"), colors.get(fill));
        }
        for (int chart = 1; chart <= 8; chart++) {
            assertVisible(colors.get("-chart-" + chart), colors.get("-background"));
            assertVisible(colors.get("-chart-" + chart), colors.get("-card"));
            assertTranslucent(colors.get("-chart-" + chart), 0.2, colors.get("chart_color_" + chart + "_trans_20"));
            assertTranslucent(colors.get("-chart-" + chart), 0.7, colors.get("chart_color_" + chart + "_trans_70"));
        }
        for (String fill : List.of("-primary", "-destructive", "-muted", "-outline-fill")) {
            String state = fill.replace("-fill", "");
            assertContrast(DerivedColors.HOVER, colors.get(state + "-hover"), colors.get(fill));
            assertContrast(DerivedColors.ARMED, colors.get(state + "-armed"), colors.get(fill));
            assertTrue(contrast(colors.get(state + "-hover"), colors.get(fill))
                    <= contrast(colors.get(state + "-armed"), colors.get(fill)), state + " hover is beyond armed");
        }
        // Ghost buttons, links and date cells hover on the background
        assertContrast(DerivedColors.HOVER, colors.get("-muted-hover"), colors.get("-background"));
        assertContrast(DerivedColors.ARMED, colors.get("-muted-armed"), colors.get("-background"));
        // The ring of an empty list, tree or table replaces its frame
        assertVisible(colors.get("-ring"), colors.get("-border"));
        // A tab close button turns from the muted text to the foreground on hover. A foreground near the minimum of
        // 6:1 can leave no room, as the muted text needs 4.5:1 on the pressed -muted
        if (contrast(colors.get("-foreground"), colors.get("-background")) >= 7.5) {
            assertContrast(DerivedColors.HOVER, colors.get("-muted-foreground"), colors.get("-foreground"));
        }
        // A pagination bullet turns from the input to the primary states
        assertContrast(DerivedColors.HOVER, colors.get("-primary-hover"), colors.get("-input"));
        assertContrast(DerivedColors.ARMED, colors.get("-primary-armed"), colors.get("-input"));
    }

    /// The translucent chart colors of Modena, as 8 bits in the stylesheet.
    private static void assertTranslucent(Color color, double opacity, Color translucent) {
        assertEquals(color, Color.color(translucent.getRed(), translucent.getGreen(), translucent.getBlue()));
        assertEquals(opacity, translucent.getOpacity(), 0.5 / 255);
    }

    /// Grays and colors of every hue, saturation and brightness.
    private static Stream<Color> colors() {
        DoubleStream brightnesses = DoubleStream.of(0.1, 0.3, 0.5, 0.7, 0.9, 1);
        return Stream.concat(brightnesses.mapToObj(Color::gray), IntStream.range(0, 24).boxed()
                .flatMap(hue -> DoubleStream.of(0.1, 0.5, 1).boxed()
                        .flatMap(saturation -> DoubleStream.of(0.1, 0.3, 0.5, 0.7, 0.9, 1)
                                .mapToObj(brightness -> Color.hsb(hue * 15, saturation, brightness)))));
    }

    private static List<Map<String, Color>> schemes(Palette palette) {
        List<Map<String, Color>> schemes = Css.rootColors(Css.load(palette.stylesheet()));
        assertEquals(2, schemes.size());
        return schemes;
    }
}
