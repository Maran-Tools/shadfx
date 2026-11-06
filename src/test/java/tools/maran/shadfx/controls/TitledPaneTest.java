package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static tools.maran.shadfx.Wcag.assertReadable;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.control.Accordion;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the titled pane and the accordion.
///
/// @author Marius Hanl
class TitledPaneTest extends ThemedBaseTest {

    @DisplayName("The panes of an accordion are outlined with one line between them")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testAccordionPanesShareOneLine(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TitledPane first = new TitledPane("First", new Label("Content"));
            Accordion accordion = new Accordion(first, new TitledPane("Second", new Label("Content")));
            accordion.setExpandedPane(first);
            render(scheme, accordion);

            for (TitledPane pane : accordion.getPanes()) {
                Region title = region(pane, ".title");
                assertEquals(colors.outlineFill(), fill(title));
                assertReadable(pane.getTextFill(), fill(title));
                assertEquals(-1, title.getBorder().getStrokes().getFirst().getInsets().getTop());
            }
        });
    }

    @DisplayName("A titled pane has an outlined title and a frame with square corners around its content")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTitledPaneHasAnOutlinedTitleAndAFramedContent(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            TitledPane titledPane = new TitledPane("Title", new Label("Content"));
            render(scheme, titledPane);

            Region title = region(titledPane, ".title");
            assertEquals(colors.outlineFill(), fill(title));
            assertEquals(colors.border(), border(title));
            assertEquals(colors.foreground(), titledPane.getTextFill());
            assertEquals(colors.mutedForeground(), fill(region(titledPane, ".arrow")));
            state(title, "hover");
            assertEquals(colors.outlineHover(), fill(title));
            state(title, "pressed");
            assertEquals(colors.outlineArmed(), fill(title));
            state(titledPane, "focused");
            assertNull(region(titledPane, ".arrow").getEffect());
            // The content has a frame with square corners, a filled child would draw over rounded ones
            Region content = region(titledPane, ".content");
            assertNull(content.getBackground());
            assertEquals(colors.border(), border(content));
            assertEquals(CornerRadii.EMPTY, borderRadii(content));
            // Its top line is the bottom line of the title
            assertEquals(new Insets(0, 1, 1, 1), content.getInsets());
        });
    }
}
