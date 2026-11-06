package tools.maran.shadfx.controls;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static tools.maran.shadfx.Wcag.assertReadable;

import java.time.LocalDate;
import java.time.chrono.HijrahChronology;
import java.util.List;

import javafx.application.ColorScheme;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Labeled;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import tools.maran.shadfx.Colors;
import tools.maran.shadfx.ThemedBaseTest;

/// Headless design tests of the date picker and its popup.
///
/// @author Marius Hanl
class DatePickerTest extends ThemedBaseTest {

    /// The ring, the gap and today's inner ring of focused today.
    private static final List<Insets> FOCUSED_TODAY = List.of(new Insets(1), new Insets(3), new Insets(4),
            new Insets(5));

    @DisplayName("A date picker is outlined with one border and a muted arrow")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testDatePickerIsOutlinedWithOneBorder(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            DatePicker datePicker = new DatePicker(DATE);
            render(scheme, datePicker);

            assertEquals(colors.outlineFill(), fill(datePicker));
            assertEquals(colors.outline(), border(datePicker));
            assertEquals(colors.outlineFill(), fill(region(datePicker, ".arrow-button")));
            assertEquals(List.of(colors.mutedForeground()), fills(region(datePicker, ".arrow")));
            assertEquals(Insets.EMPTY, datePicker.getEditor().getBorder().getInsets());
            Region arrowButton = region(datePicker, ".arrow-button");
            state(arrowButton, "hover");
            assertEquals(colors.outlineHover(), fill(arrowButton));
            state(arrowButton, "pressed");
            assertEquals(colors.outlineArmed(), fill(arrowButton));
        });
    }

    @DisplayName("The date picker popup is padded, its parts have the background, not the one of the picker's parent")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testDatePickerPopupIsPaddedAndItsPartsHaveTheBackground(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            DatePicker datePicker = new DatePicker(DATE);
            Stage stage = stage(scheme, inverse(), styled(new StackPane(datePicker), "inverse"));
            datePicker.show();
            Parent popup = popupRoot(stage);

            assertEquals(quarterEm(datePicker.getEditor().getFont()), region(popup, ".date-picker-popup").getPadding());
            assertEquals(colors.background(), fill(region(popup, ".calendar-grid")));
            assertEquals(colors.background(), fill(region(popup, ".month-year-pane")));
            assertEquals(colors.mutedForeground(), textFill(popup, ".day-name-cell"));
        });
    }

    @DisplayName("A hovered day is filled like a ghost button")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testHoveredDayIsFilledLikeAGhostButton(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            DateCell day = day(showPopup(scheme, new DatePicker(DATE)));
            state(day, "hover");

            assertEquals(colors.mutedHover(), fill(day));
            assertEquals(colors.foreground(), day.getTextFill());
            assertEquals(colors.border(), border(day));
        });
    }

    /// Today is only marked in the current month.
    @DisplayName("Selected today is the primary with an inner ring, focused when the popup is shown")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testSelectedTodayIsPrimaryWithAnInnerRing(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Labeled today = (Labeled) showPopup(scheme, new DatePicker(LocalDate.now())).lookup(".today");

            assertEquals(List.of(colors.ring(), colors.primary(), colors.primaryForeground(), colors.primary()),
                    fills(today));
            assertEquals(FOCUSED_TODAY, insets(today));
            clearState(today, "focused");
            assertEquals(List.of(colors.primaryEdge(), colors.primary(), colors.primaryForeground(), colors.primary()),
                    fills(today));
            assertEquals(List.of(new Insets(1), new Insets(2), new Insets(3), new Insets(4)), insets(today));
            assertEquals(colors.primaryForeground(), today.getTextFill());
        });
    }

    @DisplayName("Today is outlined, the selected day keeps the primary when hovered")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testTodayIsOutlinedAndTheSelectedDayKeepsThePrimary(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Parent popup = showPopup(scheme, new DatePicker(otherDayThisMonth()));
            Labeled today = (Labeled) popup.lookup(".today");
            Labeled selected = (Labeled) popup.lookup(".selected");

            assertEquals(List.of(colors.primaryEdge(), colors.background()), fills(today));
            assertReadable(today.getTextFill(), fills(today).getLast());

            clearState(selected, "focused");
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(selected));
            assertEquals(colors.primaryForeground(), selected.getTextFill());
            state(selected, "hover");
            assertEquals(List.of(colors.primaryEdge(), colors.primary()), fills(selected));
        });
    }

    @DisplayName("The keyboard focus is a ring on today, the selected and any other day (WCAG 2.4.7)")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testKeyboardFocusIsARingOnAnyDay(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Parent popup = showPopup(scheme, new DatePicker(otherDayThisMonth()));
            Region today = region(popup, ".today");
            Region selected = region(popup, ".selected");
            Region day = day(popup);

            for (Region cell : List.of(today, selected, day)) {
                state(cell, "focused");
                assertEquals(colors.ring(), fill(cell), cell::toString);
            }
            assertEquals(colors.primaryEdge(), fills(today).get(2));
            assertEquals(FOCUSED_TODAY, insets(today));
            assertEquals(List.of(new Insets(1), new Insets(3)), insets(day));
        });
    }

    @DisplayName("Days of the other months are muted, the hover stands out from them as well")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testDatePickerDaysOfOtherMonthsAreMuted(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Parent popup = showPopup(scheme, new DatePicker(DATE));

            for (String month : List.of(".previous-month", ".next-month")) {
                DateCell day = (DateCell) popup.lookup(month);
                assertEquals(colors.muted(), fill(day));
                state(day, "hover");
                assertEquals(colors.mutedHover(), fill(day));
                assertReadable(day.getTextFill(), fill(day));
            }
        });
    }

    @DisplayName("The second date of a Hijrah date picker is muted, the text color when hovered or selected")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testHijrahDatePickerSecondDateIsMuted(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            DatePicker datePicker = new DatePicker(DATE);
            datePicker.setChronology(HijrahChronology.INSTANCE);
            Parent popup = showPopup(scheme, datePicker);
            DateCell day = (DateCell) popup.lookup(".next-month");
            Text date = (Text) day.lookup(".secondary-text");
            DateCell selected = (DateCell) popup.lookup(".selected");

            assertEquals(colors.mutedForeground(), textFill(popup, ".secondary-label"));
            assertEquals(colors.mutedForeground(), date.getFill());
            assertReadable(date.getFill(), fill(day));
            state(day, "hover");
            assertEquals(day.getTextFill(), date.getFill());
            assertEquals(selected.getTextFill(), ((Text) selected.lookup(".secondary-text")).getFill());
        });
    }

    @DisplayName("The date picker header is flat, like the calendar of shadcn/ui")
    @ParameterizedTest
    @EnumSource(ColorScheme.class)
    void testDatePickerHeaderIsFlat(ColorScheme scheme) {
        runOnFxThread(() -> {
            Colors colors = Colors.of(scheme);
            Parent popup = showPopup(scheme, new DatePicker(DATE));
            assertEquals(2, popup.lookupAll(".month-year-pane > .spinner").size());
            for (Node node : popup.lookupAll(".month-year-pane > .spinner")) {
                Region spinner = (Region) node;
                assertNull(spinner.getBackground());
                assertNull(spinner.getBorder());
                assertEquals(Insets.EMPTY, spinner.getPadding());
                assertEquals(colors.foreground(), textFill(spinner, ".spinner-label"));
                for (String arrow : List.of(".left-arrow", ".right-arrow")) {
                    assertEquals(List.of(colors.mutedForeground()), fills(region(spinner, arrow)));
                    assertEquals(List.of(Insets.EMPTY), insets(region(spinner, arrow)));
                    assertNull(region(spinner, arrow).getEffect());
                }
                Region button = region(spinner, ".button");
                assertEquals(Color.TRANSPARENT, fill(button));
                assertEquals(Color.TRANSPARENT, border(button));
                state(button, "hover");
                assertEquals(colors.mutedHover(), fill(button));
                state(button, "armed");
                assertEquals(colors.mutedArmed(), fill(button));
            }
        });
    }


    private static DateCell day(Parent popup) {
        return (DateCell) popup.lookupAll(".day-cell").stream()
                .filter(cell -> !cell.getStyleClass().contains("today")
                        && !cell.getStyleClass().contains("selected")
                        && !cell.getStyleClass().contains("previous-month")
                        && !cell.getStyleClass().contains("next-month"))
                .findFirst()
                .orElseThrow();
    }
}
