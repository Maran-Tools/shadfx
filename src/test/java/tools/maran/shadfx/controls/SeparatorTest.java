package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the separator.
///
/// @author Marius Hanl
class SeparatorTest extends ThemedBaseTest {

    @DisplayName("A separator is a sharp 1px line in the border color")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSeparatorIsASharpLine(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Separator horizontal = new Separator();
            Separator vertical = new Separator(Orientation.VERTICAL);
            render(scheme, new VBox(horizontal, vertical));

            for (Separator separator : List.of(horizontal, vertical)) {
                Region line = region(separator, ".line");
                assertEquals(List.of(colors.border()), fills(line));
                assertEquals(List.of(Insets.EMPTY), insets(line));
                Set<BorderWidths> widths = line.getBorder().getStrokes().stream().map(BorderStroke::getWidths)
                        .collect(Collectors.toSet());
                assertEquals(Set.of(BorderWidths.EMPTY), widths);
            }
            assertEquals(1, region(horizontal, ".line").getHeight());
            assertEquals(1, region(vertical, ".line").getWidth());
        });
    }
}
