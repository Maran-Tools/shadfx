# ShadFX details

The long form of the accessibility section, the notes and the naming of the README.

## Accessibility

Meets WCAG 2.2 AA in what a theme decides, the colors, the focus and the sizes, also for the colors derived by any
`Palette` that passes `checked()`, whose foreground has a contrast of at least 6:1 on its background.

### Criteria

- 1.4.3 Contrast (Minimum): 4.5:1 for text. The muted, primary and destructive text meets it on the background, the
  card, the stripes, the outline fill, `-muted` and its hover and pressed fills
- 1.4.11 Non-text Contrast: 3:1 for the borders of text fields, check boxes and radio buttons, the focus ring, check
  marks, slider, progress, scroll bar, chart colors, the selection, focused menu items, the selected state of toggle
  buttons, tabs and dates, and the controls in a selected cell. Combo boxes, choice boxes, color and date
  pickers and spinners keep the light border of shadcn/ui, as their arrow identifies them. The chart colors of
  shadcn/ui take another Tailwind color where they are below 3:1, and move toward the foreground where a custom
  background needs it. Translucent bubbles have a ring in the chart color, pie slices and stacked bars a gap between
  them
- 1.4.1 Use of Color: links are underlined
- 2.4.7 Focus Visible: a focus ring on every focusable control. A list, tree or table shows it on its focused cell,
  an empty one inside its border
- 2.5.8 Target Size (Minimum): pointer targets of at least 24 x 24 px, also slider thumbs, tab close buttons, the tab
  menu button and pagination bullets, whose visible part keeps its size. The split pane divider is a 24 px target over
  the panes. Check boxes, radio buttons and links meet it with 4 px between them (spacing exception), tree arrows as a
  double click on the row expands it too (equivalent exception). The arrows of a spinner are 24 px targets side by
  side (`Spinner.STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL`, `STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL`,
  `STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL`). Stacked, JavaFX halves their height, an editable spinner has typing as the
  equivalent. The squares of the color picker, whose size JavaFX fixes, have "Custom Color..." as the equivalent. Most
  sizes are met at the default font size and follow it in `em`, like the `rem` sizes of shadcn/ui, so a smaller font
  makes the targets smaller. The slider thumb, pagination buttons, tab close and menu buttons, tool bar overflow
  button and the month and year buttons of the date picker keep 24 px, the horizontal spinner arrows their 24 px width

### Exceptions

Not met:

- 2.5.8 Target Size (Minimum): scroll bars are 16 px wide, without arrows, like the scroll bars of operating systems
  and browsers. 24 px would take too much space. The table menu button is as wide as the scroll bar, and the stacked
  arrows of a spinner that is not editable are half its height, JavaFX fixes both. List and tree cells have no
  minimum height, so a fixed cell size of the application is kept, they are 23 px at a 12 px font
- 1.4.11 Non-text Contrast: a selected row of a list, tree or table without focus is only filled with
  `-muted-armed`. With focus, a primary below 3:1 has a bar on the left, which scrolls with the columns of a table.
  The focused one of several selected rows or cells is only filled with `-primary-hover`
- 1.4.13 Content on Hover or Focus: a tooltip cannot be hovered
- 2.4.7 Focus Visible: a focused custom menu item shows no keyboard focus, as JavaFX does not tell it from a hover.
  After a click, the focus is not visible while it moves over selected rows or cells, as the arrow keys do not set
  `:focus-visible`

Also, mostly meets 2.4.13 Focus Appearance (AAA): a ring of at least 2 px in `-ring` with 3:1 on the background, around
every focusable control, cell, date cell, color palette square and selected tab. Not met:

- Focused selected cells, the selected combo box item, focused menu items and menu bar buttons are filled with
  `-primary` and have a 1 px `-primary-edge` border, selected rows a 3 px bar on the left. Fill, edge or bar reach 3:1
  on the background. The 3:1 of focused and unfocused is met by the fill where the primary itself has 3:1, not where
  only the edge or bar is moved to 3:1. The focused cell of a selection is filled with `-primary-hover` for the
  keyboard focus, without a ring of its own
- Focused choice box items are only filled with `-muted-hover`
- An editable combo box, date picker and color picker in a cell keep the ring around them, which a tight cell clips.
  The other controls in a cell have it inside

### Differences from shadcn/ui

- Hover and pressed states: WCAG has no criterion for them. Unlike shadcn/ui, which has weak hovers and no pressed
  color, the neutral fills (secondary, outline, ghost and toggle buttons, combo boxes, choice boxes and color pickers)
  move toward the foreground like Material state layers, to a contrast of at least 1.15:1 on hover and 1.3:1 when
  pressed or showing, with the foreground readable on them. Where a palette leaves no room for that, the neutral fills
  move closer to the background, on a mid-tone background their states move away from the foreground. Links take the
  states of the ghost button, their text stays readable on them
- Buttons are outlined, only the default button (`Button.setDefaultButton(true)`), e.g. the one of a dialog, is
  filled with the primary, as on the desktop. A variant changes that, e.g. `primary` or `destructive`. The default
  variant of shadcn/ui is primary
- A selected toggle button is filled with the primary, an unselected one is outlined
- Focused menu items, the selected combo box item and menu bar buttons are filled with the primary instead of the
  neutral accent. Focused choice box items stay neutral with a check on the selected one, like the select of shadcn/ui
- The selected tab is underlined with the primary. The tabs of shadcn/ui are the floating tab pane
  (`TabPane.STYLE_CLASS_FLOATING`), whose selected tab is filled with the primary instead of the background, and whose
  bar and tabs have the radii of the buttons and menu items, 8 px and 6 px at a 12 px font instead of 10 px and 8 px
- The split pane divider is a muted bar between two lines instead of one line
- The slider thumb is filled with the primary instead of the background with a primary border
- Rows of lists, trees and tables have no hover fill, as in JavaFX. The table of shadcn/ui fills a hovered row
- Table column headers keep the bold, centered text of JavaFX. The table head of shadcn/ui is medium and left-aligned
- The title of a titled pane is filled like an outlined button and framed like a card, with the arrow on the left as
  in JavaFX. The accordion of shadcn/ui has unframed triggers with a line below and the chevron on the right. An
  `Accordion` has a 3 px padding, the room for the focus ring of its panes
- The date picker keeps the grid of Modena: square, framed days, those of the other months filled with `-muted`. The
  calendar of shadcn/ui has unframed, rounded days
- Charts keep the grid lines, axis lines, tick marks, line symbols and square bars of JavaFX. The chart examples of
  shadcn/ui only show horizontal grid lines, without axis lines, tick marks or dots on the lines, and round their bars
- The menu bar spans the window with square buttons, as on the desktop. The menubar of shadcn/ui is a rounded box
- Lists, trees, tables, scroll panes and split panes keep square corners, as they fill their area. A text area is
  rounded like a text field
- The borders of text fields, check boxes and radio buttons, the focus ring and the text colors move toward the
  foreground where needed for WCAG AA
- The sizes of the controls are the ones of JavaFX
- The headings `h1` - `h6` only set the font size, no weight
- The dialog and alert icons and the chevron of the details button stay the ones of Modena

## Notes

- A `Dialog` without an owner needs the stylesheets on its scene as well, `dialog.getDialogPane().getScene()`
- Popups follow the color scheme of their owner. When you set it, set it on dialogs and other stages as well, they
  keep the one of the OS
- The focus ring is drawn 3 px outside the control, like the ring of shadcn/ui. A container that clips, e.g. the
  content of a `ScrollPane`, cuts it off at its edge, so give the content a padding. Cells, tab, split and titled
  panes have the ring inside where needed. A `Pagination` clips as well, its page buttons have room for the ring with
  the page information below them, the default
- The theme is a scene stylesheet, so it wins over values set in code and over the stylesheet of a custom control
  (`getUserAgentStylesheet()`) on the same property. Style such a control's own parts, not its cells or its
  background. A `Text` has the text color of a label, set another one with a color class or `-fx-fill` in your own
  stylesheet
- The color classes `primary`, `muted` and `destructive` are for labels, texts and icons. On a `Button`,
  `MenuButton` or `SplitMenuButton`, `primary` and `destructive` are the variants. Buttons, toggle buttons, text
  inputs, combo boxes, choice boxes and color pickers keep their colors, set their text in your own stylesheet
  instead, e.g. `-fx-text-fill: -primary-text` or `-fx-text-fill: -destructive-text`. On other controls with a text,
  e.g. check boxes, radio buttons, links and titled panes, the classes color the text, not the graphic
- A color class on a graphic takes the text color of the fill it sits on: a focused selected cell, the selected combo
  box item, a default, primary or destructive button, a selected toggle button, a focused menu item, a menu bar
  button, the selected floating tab, the selected date and the tooltip. On neutral controls, cards and in popups it
  keeps its own color. A link in a focused selected cell takes the text color of the cell and the states of a primary
  button
- Controls in a focused selected cell stay visible on its fill. A container with its own fill in it, e.g. a tool bar,
  tab pane or nested list, takes the text color and the input borders of the cell, which can be invisible on that
  fill. A `card` keeps its own colors
- A cell with the `:editing` pseudo-class, which JavaFX does not set yet, draws the frame of its editor, which stays
  sharp at every font size
- The content of a `TitledPane` or `SplitPane` has the frame, with square corners, so a list, tree, table, text area,
  scroll or split pane in it has none of its own. The content of a `TabPane` has no frame, a list, tree, table or
  text area in it keeps its own
- A `card` does not clip its content to its rounded corners, so keep its padding. Controls on it keep the
  background, e.g. lists, tables, tab headers and scroll bars. A `ScrollPane` and a `SplitPane` take the color of the
  card
- The Modena style classes `left-pill`, `center-pill` and `right-pill` join buttons and toggle buttons. A tool bar
  with `bottom`, or `right` when vertical, has its border on the other side
- The `HTMLEditor` of `javafx.web` and the incubating `RichTextArea` are not styled

## Naming

- `Theme.of(Palette)` creates the theme, changed with the `with*` methods, e.g. `withPalette(Palette)`, and
  `stylesheets(String... own)` returns the stylesheets to set on a scene, the own stylesheets last
- `Palette` holds the colors, created with `Palette.of(...)` and changed with the `with*` methods. A method with one
  color sets it for both color schemes, one with two colors sets the light and the dark one
- `Corners` are `ROUNDED` (default) or `SHARP`, the radii scale with the font size like the rem of Tailwind
- The effects, the shadows of the popups and the card, are included by default, `withEffects(false)` leaves them out
- `Spacing` presets are `COMPACT`, `DEFAULT` or `SPACIOUS`, named after the spacing presets of Godot
- `Styles` holds the style classes as constants, named after the class, e.g. `P_4` for `p-4`. They are included by
  default, `withUtilities(false)` leaves them out
- Looked-up colors follow shadcn/ui: `-primary` is the color, `-primary-foreground` the text on it, `-primary-hover`
  and `-primary-armed` its states
- The primary moves only as far as WCAG AA needs: `-primary-text` is the text (4.5:1), `-primary-edge` the edge of
  a primary fill that shows a state, e.g. a selected toggle, the progress bar or the radio dot, and the primary as a
  line, e.g. the tab underline. It is the primary, so the fills are flat, and only moves to 3:1 where the primary
  has not. Buttons have no edge, their label identifies them
- The text is `-foreground`, the primary and destructive fills set theirs, `-primary-foreground` and
  `-destructive-foreground`. The ladder of Modena picks the text by brightness, not contrast, so no cutoff fits every
  palette
