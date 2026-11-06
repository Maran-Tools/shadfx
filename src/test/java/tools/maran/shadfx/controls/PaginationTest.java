package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static tools.maran.shadfx.Wcag.assertReadable;
import static tools.maran.shadfx.Wcag.assertVisible;

import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.Pagination;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the pagination.
///
/// @author Marius Hanl
class PaginationTest extends ThemedBaseTest {

    @DisplayName("The current page of a pagination is primary")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testPaginationCurrentPageIsPrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Pagination pagination = new Pagination(10);
            pagination.setPageFactory(page -> new Label("Page " + page));
            render(scheme, pagination);

            List<Node> pages = List.copyOf(pagination.lookupAll(".number-button"));
            assertEquals(colors.primary(), fill((Region) pages.getFirst()));
            assertEquals(colors.outlineFill(), fill((Region) pages.getLast()));
            assertVisible(fill((Region) pages.getFirst()), fill((Region) pages.getLast()));
            assertEquals(colors.foreground(), fill(region(pagination, ".left-arrow")));
            assertEquals(colors.foreground(), fill(region(pagination, ".right-arrow")));
            for (Node page : pages) {
                assertReadable(((Labeled) page).getTextFill(), fill((Region) page));
            }
        });
    }

    @DisplayName("Pagination bullets have the primary states, the current one is the primary with its edge")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testPaginationBulletsHaveThePrimaryStates(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Pagination bullets = styled(new Pagination(10), Pagination.STYLE_CLASS_BULLET);
            render(scheme, bullets);
            List<Node> all = List.copyOf(bullets.lookupAll(".bullet-button"));
            Region current = (Region) all.getFirst();
            assertEquals(List.of(Color.TRANSPARENT, colors.primaryEdge(), colors.primary()), fills(current));
            Region bullet = (Region) all.getLast();
            assertEquals(List.of(Color.TRANSPARENT, colors.input()), fills(bullet));
            state(bullet, "hover");
            assertEquals(List.of(Color.TRANSPARENT, colors.primaryHover()), fills(bullet));
            state(bullet, "armed");
            assertEquals(List.of(Color.TRANSPARENT, colors.primaryArmed()), fills(bullet));
        });
    }

    @DisplayName("The arrows are centered in their buttons")
    @ParameterizedTest
    @ValueSource(booleans = { false, true })
    void testArrowsAreCenteredInTheirButtons(boolean bullet) {
        runOnFxThread(() -> {
            Pagination pagination = new Pagination(5);
            if (bullet) {
                pagination.getStyleClass().add(Pagination.STYLE_CLASS_BULLET);
            }
            render(ColorScheme.LIGHT, pagination);

            for (String side : List.of("left", "right")) {
                Region button = region(pagination, "." + side + "-arrow-button");
                Bounds arrow = region(button, "." + side + "-arrow").getBoundsInParent();
                assertEquals(button.getWidth() / 2, arrow.getCenterX(), 0.5);
            }
        });
    }
}
