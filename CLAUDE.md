# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Prerequisite

- The owner is a Java and JavaFX expert and contributor
- This is the codebase of the owner

## Project

shadcn/ui for JavaFX: a ready-to-use theme for all controls, styled with the app's own accent color(s).

- Follows shadcn/ui and Tailwind (neutral colors, radii)
- Intended rich-client deviation: buttons are outlined and the primary only fills the default button, as on the
  desktop. It also fills selected toggle buttons (outlined otherwise, accent on hover) and menu hover, and underlines
  the selected tab
- Stronger states than shadcn/ui, which has weak hovers and no pressed color: neutral fills move toward the foreground
  (Material state layers) to at least 1.15:1 on hover and 1.3:1 when pressed (`DerivedColors.HOVER`, `ARMED`), links
  take the states of the ghost button. Neutral fills move toward the background where the foreground leaves no room
  for them
- Accent color: one primary for both schemes or one per light/dark scheme. Hover, pressed, the text on it, borders etc.
  are derived (`DerivedColors`), but each can be overridden
- The `MARAN` preset (`Preset`) is the [Maran Tools Theme](https://claude.ai/artifact/WjkR4W6V6x2cE1wxAf4r1E) design
  system, the source of the Maran Tools colors. Keep both in sync
- Minimal: no more colors than needed, and the CSS only overrides what Modena needs changed
- Scene stylesheets on top of Modena, not a user agent stylesheet: the theme wins over Modena by origin. A standalone
  user agent theme (values set in code win, every window styled) would need most of Modena rewritten, reconsider later
- Cells get no min height, apps set a fixed cell size (`setFixedCellSize`) that the theme must not break
- Table cells and their editors are centered (`center-left`), also in rows above 24 px, which JavaFX aligns to the top
- The chart colors keep the hues of shadcn/ui, also where two are similar, another shade or neighboring Tailwind
  color only where needed for 3:1
- Headings (`h1` - `h6`) only set the font size, no weights (intended deviation from shadcn/ui typography)
- States of the sibling libraries without a Modena color, e.g. `:invalid` of extended-table cells, are styled by the
  app (the sampler does it in `sampler.css`), not by the theme
- A cell with `:editing` (not in JavaFX yet, e.g. set by extended-table) draws the frame of its editor on whole
  pixels, the editor is transparent. Without it the editor draws the frame itself
- The editors of cells (text field, combo box, choice box, text area, check box) are styled for `:editing`, without
  class names of extended-table, which needs no stylesheet of its own. A combo box in an `:editable` cell
  (set by extended-table) or a disabled one is transparent, the editor of a JavaFX cell keeps its frame
- Tree rows with the wrong `-fx-indent` (10 px instead of 1em, with `.virtual-flow:disabled` rules) are a JavaFX bug that
  is fixed in the newest version. Do not work around it, test it or report it
- The dialog and alert icons stay the PNGs of Modena for now, they are not replaced
- WCAG 2.2 AA, also for derived colors (contrast 4.5:1 text, 3:1 non-text, visible focus, 24 px pointer targets with
  the visible part keeping its size). AA is the baseline, not stricter: primary fills keep the exact primary, those that
  show a state with a `-primary-edge`, the primary itself (flat) or moved to 3:1 where the primary has not, buttons
  have no edge. Only text uses `-primary-text` (4.5:1).
  Exceptions for desktop: 16 px scroll bars (2.5.8), 1.4.13 Content on Hover, the keyboard focus of custom menu items
  (2.4.7, a JavaFX bug), the fill of selected rows without focus (1.4.11) (see `DETAILS.md`)
- Selected rows have no outline: the viewport clips its top line on the first row and the row lines double it. The
  lines of the rows and columns continue through them. Focused, they have a 3 px `-primary-edge` bar on the left, which
  is only visible where the primary is below 3:1, and none without focus. Selected cells keep their outline
- The selection without focus is `-muted-armed` (`-fx-selection-bar-non-focused`), as `-muted` is not visible on stripes
- The focused row or cell that is not selected has a 2 px `-ring` for any focus (`:focused`), as JavaFX does not set
  `:focus-visible` by the arrow keys after a click. The ring is inside, above the line of the row, so the row lines stay
  visible
- The focused selected row or cell is filled with `-primary-hover` without a ring, only for the keyboard focus
  (`:focus-visible`), so a clicked one keeps the exact primary. Not 3:1 (1.4.11) and not visible after a click (2.4.7),
  both are exceptions (see `DETAILS.md`). No inner ring there and no color instead of the ring: one with 3:1 looks selected
- Target 2.4.13 Focus Appearance (AAA) where cheap: focus indicator at least 2px and 3:1 between focused and unfocused
- API: `Theme.of(Palette).withPalette(..).withCorners(..).withEffects(..).withSpacing(..).withFontSize(..)
  .withUtilities(..).stylesheets(String... own)`, rounded corners, the effects (shadows of popups and the card),
  default spacing, the font size of the platform and the utility classes by default. `Spacing` scales the `p-*` and
  `gap-*` classes and the card padding. `Styles` holds every style class as a constant, which a test checks against
  the stylesheets
- `DETAILS.md` is the long form of the README accessibility section, notes and naming, for reviews. Keep both in sync
