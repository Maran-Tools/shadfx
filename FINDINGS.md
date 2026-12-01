# Findings

JavaFX bugs and feature requests found while working on ShadFX and its sibling libraries, to be fixed or added
in JavaFX.

## Keyboard focus moved with `requestFocus()` loses `:focus-visible`

Behaviors that move the focus on a key press call `requestFocus()`, which clears `:focus-visible`, also when the node
already has the focus. The focus ring disappears although the focus was moved by the keyboard.

- `AccordionBehavior`: the arrow keys, Home, End, Page Up, Page Down, Ctrl+(Shift+)Tab and Ctrl+Page Up/Down call
  `TitledPane.requestFocus()` (`moveForward`, `moveBackward`, `home`, `end`, `pageUp`, `pageDown`)
- `TitledPaneBehavior`: Space calls `TitledPane.requestFocus()` after toggling the pane
- `TabPaneBehavior`: the arrow keys, Home, End, Ctrl+(Shift+)Tab and Ctrl+Page Up/Down call `TabPane.requestFocus()`
  (`moveSelection`). Ctrl+Tab from inside the tab content moves the focus to the `TabPane` without a focus ring
- `ToggleButtonBehavior`: the arrow keys select the next or previous toggle of a `ToggleGroup` and call
  `requestFocus()` on it (`traverse`), so radio buttons and toggle buttons lose the focus ring
- `DatePickerContent`: the arrow keys move the focus between the date cells with `requestFocus()`, ShadFX styles
  `:focused` there instead
- `ContextMenuContent`: the arrow keys move the focus between the items with `requestFocus()`. A mouse hover focuses an
  item as well, so CSS can not show the keyboard focus of a `CustomMenuItem` (e.g. in the tool bar overflow menu)
  without filling a form in a menu on hover. ShadFX leaves custom items unfilled, they show no keyboard focus

Fix: request the focus with `NodeHelper.requestFocusVisible(node)`, as `TopMostTraversalEngine` does.
`requestFocusTraversal(...)` can not target a specific node.

## The initial focus of a window has no `:focus-visible`

When a window is shown, `Scene.focusInitial()` focuses the first node with `traverseToFirst()`, which uses
`TraversalMethod.DEFAULT` and does not set `:focus-visible`. The initially focused node, e.g. the default button of a
dialog, therefore shows no focus ring, so the user does not see what Enter or Space acts on until pressing Tab.
Browsers show `:focus-visible` on an initially focused element as long as no pointer was used.

Fix: set `:focus-visible` for the initial focus (`TraversalMethod.KEY` in `traverseToFirst` when called by
`focusInitial`), as a mouse press clears it anyway.

## Home and End in `Accordion` collapse an expanded pane

`AccordionBehavior.home` and `end` call `setExpanded(!tp.isExpanded())`, so they collapse the first or last pane when it
is already expanded. Page Up/Down and Ctrl+Page Up/Down only expand.

Fix: `tp.setExpanded(true)`.

## Clicking outside a focused control keeps its focus

A mouse press on a node that is not focus traversable (a pane, a label, empty space) does not move the focus, so the
previously focused list, tree or table keeps `:focused` and `:focus-within`. Browsers move the focus to the body
instead. A focus border on these controls therefore stays after clicking away, so ShadFX does not change their border.
`Scene` only clears `:focus-visible` on a mouse press (`pressedHandler`).

## `Spinner` has no `:editable` pseudo-class

`ComboBoxBase` sets `:editable`, `Spinner` does not, and only its text field gets `:readonly`. A focus ring for typing
(`:contains-focus`) can therefore not be limited to an editable spinner, so a non-editable spinner shows it on a mouse
click as well, unlike a non-editable combo box or date picker (`:focus-visible`).

Fix: set `:editable` on `Spinner`, like `ComboBoxBase`.

## The prompt text of a `ComboBox` can not be styled

When a non-editable `ComboBox` shows its prompt text, `ComboBoxListViewSkin.updateDisplayNode` gives the button cell
`:filled` and `:selected`, although the cell is empty (`isEmpty()`). The cell has the same pseudo-classes as one that
shows a value, so CSS can not mute the prompt text, as the prompt of a text field and the placeholder of the select of
shadcn/ui are.

Fix: keep `:empty` on the button cell while it shows the prompt text, or add a pseudo-class for it, e.g. `:prompt`.

## The color palette of `ColorPicker` assumes a fixed square size

`ColorPalette` hard-codes the size of its color squares (`SQUARE_SIZE + 1`, 16 px) instead of using their laid out
size, so styling the squares larger, e.g. with `-fx-padding` on `.color-square` to reach the 24 px target size of
WCAG 2.5.8, breaks the palette:

- `ColorPickerGrid.computePrefWidth` and `computePrefHeight` return `16 * columns` and `16 * rows`
- A mouse drag maps the pointer to a square with `t.getX() / (SQUARE_SIZE + 1)`, so it picks the wrong color
- `setFocusedSquare` positions the hover square with offsets that only fit the default size, so it is misplaced

Fix: compute the preferred size from the squares, find the square under the pointer from the layout (or the pick
result) and position the hover square at the bounds of the focused square.

## The content of a `TitledPane` is not clipped to its rounded corners

`TitledPaneSkin` clips its content with a plain `Rectangle` for the expand animation, and a `Region` never clips its
children to its background radii. A child with its own background that fills the content, e.g. a colored pane, paints
its square corners over the rounded border of the content. ShadFX keeps the corners of the content square instead.

Fix: clip the content to the shape of its background, e.g. with the radii of its first background fill.

## The last visible row of a table can not be styled

When the rows of a `TableView` end exactly at its bottom, the bottom border of the last row lies on the border of the
table, which shows a 2px line that steps to 1px under the vertical scroll bar. The table of shadcn/ui removes the
border of the last row (`[&_tr:last-child]:border-0`), but the cells of a `VirtualFlow` are reused and not ordered
like the items, so CSS can not select the last row.

Fix: a pseudo-class for the last row of a `VirtualFlow`, e.g. `:last-visible` or `:last` for the last item.

## The row of a selected cell can not be styled

With the cell selection, a `TableRow` or `TreeTableRow` gets neither `:selected` nor `:focused` when one of its cells
is selected or focused (`updateSelection`, `updateFocus`). A selected row covers the line of the row above with its
outline and comes to the front with `-fx-view-order`. A selected cell can not: `TableCellSkinBase` clips it to its
bounds, and its row could not come to the front either, as the rows are not ordered like the items. The outline of a
selected cell therefore starts 1px lower than the one of a selected row, and two selected cells above each other have a
2px line between them.

Fix: a pseudo-class on the row of a selected or focused cell, e.g. `:cell-selected` and `:cell-focused`, and no clip
on the cell, or one that only clips its content.

## Modena does not style `CheckBoxTreeTableCell`

`CheckBoxTreeTableCell` adds the style class `check-box-tree-table-cell`, which neither Modena nor Caspian style, while
Modena styles `check-box-table-cell` of `CheckBoxTableCell`. The check box in a tree table therefore differs from the
one in a table: it is dimmed while the tree table is not editable, has the font size and padding of a cell instead of
being smaller and centered, keeps the gradient of a check box, and is not highlighted in a focused selected row. The
selected rules of `check-box-table-cell` already name the `.tree-table-view`, but no cell of a tree table has that
class, so these rules never match. The same goes for the high contrast themes (`blackOnWhite.css`, `whiteOnBlack.css`,
`yellowOnBlack.css`). A tree table cell with that class still gets the padding of `.tree-table-cell`, which comes later
in Modena.

Fix: add `.check-box-tree-table-cell` to the selectors of `.check-box-table-cell` in Modena, and use it in the
`.tree-table-view` rules of Modena and the high contrast themes. Its padding has to come after the one of
`.tree-table-cell`. The style class itself is right, it is named like the ones of the other tree table cells.

## `CheckBox` sets its alignment like an application

`CheckBox.initialize()` calls `setAlignment(Pos.CENTER_LEFT)`, so the property has the style origin `USER` and a user
agent stylesheet can not set `-fx-alignment`. `RadioButton.initialize()` applies the same value with a `null` origin for
exactly this reason. `CENTER_LEFT` is the default of `Labeled` anyway.

Fix: remove the call.

## The table menu button is as wide as the vertical scroll bar

`TableHeaderRow` lays out the button that shows the column menu (`.show-hide-columns-button`) with the preferred width
of the vertical scroll bar of the `VirtualFlow`, not with its own. With a narrow scroll bar, as in ShadFX (16 px), the
button can not be styled wider, e.g. to reach the 24 px target size of WCAG 2.5.8.

Fix: lay out the button with the larger of its own preferred width and the one of the scroll bar.

## The tab menu button grows by its bottom padding

`TabControlButtons.layoutChildren` and the one of its `.container` lay out their child with the height
`getHeight() - snappedTopInset() + snappedBottomInset()`, adding the bottom padding instead of subtracting it. A bottom
padding on `.control-buttons-tab` or `.container` therefore makes the button taller and moves its arrow down instead of
up, so the button can only be moved up with a translate. ShadFX centers it on the tabs with `-fx-translate-y`.

Fix: subtract the bottom inset, `getHeight() - snappedTopInset() - snappedBottomInset()`.

## `ladder()` picks the text color by brightness, not by contrast

`ladder()` measures the color by `Utils.calculateBrightness`, `0.3 R + 0.59 G + 0.11 B` of the gamma encoded channels
(Rec. 601 luma), while WCAG uses the relative luminance, `0.2126 R + 0.7152 G + 0.0722 B` of the linear channels. Both
agree on grays, but not on saturated colors: greens are measured darker, reds and blues brighter. With Modena's steps
at 45% and 46%, `#409c11` gets white text at 3.5:1, below WCAG AA. No single cutoff is readable for all colors, so
ShadFX sets the text colors instead of using the ladder.

Fix: a function that picks the candidate with the highest contrast (WCAG) on the color, like `contrast-color()` of CSS
Color Level 5:

```css
-fx-text-base-color: contrast-color(-fx-color, -fx-light-text-color, -fx-dark-text-color);
```

A new function, as changing `ladder()` breaks the stylesheets tuned to its brightness, e.g. Modena's.

## A descendant selector only checks the nearest ancestor with the classes

`CompoundSelector.stateMatches` walks up to the first ancestor that `applies` (style classes, id, type) and returns its
pseudo-class result, without trying the ancestors above it. CSS matches any ancestor. `.table-view .cell:selected .label`
therefore never matches a label in a cell of a selected row, as the nearest `.cell` is the unselected `.table-cell`,
not the selected `.table-row-cell`. ShadFX names the row and the cell instead of `.cell`.

Fix: continue with the next ancestor when the pseudo-classes of one do not match, as `applies` does.

## A CSS reset loses the value a control set itself

Since JavaFX 27 (8375363), `CssStyleHelper` resets a property whose style no longer matches to the initial value of its
`CssMetaData`, not to the value from before the style. A value set in code, by a setter or with
`applyStyle(null, ...)`, is lost, although its style origin (e.g. `USER`) is restored. JavaFX 26 restores both.

Example: a `CheckBox` with `setAlignment(Pos.CENTER)` is `CENTER_LEFT` after an application style for `-fx-alignment`
matched once.

Fix: track the value from before the style together with its origin.

## Style classes outweigh pseudo-classes in the specificity

`Match` computes the specificity as `(ids << 8) | (classes << 4) | pseudoClasses`, so one style class more beats any
number of pseudo-classes. CSS counts classes and pseudo-classes together (Selectors Level 3, `b`), so
`.list-view.bordered .list-cell` would lose to `.list-view .list-cell:filled:selected` there, but wins in JavaFX.
The 4 bit fields also overflow into each other from 16 classes or pseudo-classes, and type selectors are not counted.

Fix: count classes and pseudo-classes in one field, and widen the fields. A behavior change for existing
stylesheets, so it might need to be opt-in.

## `scrollToColumn` ignores the vertical scroll bar and the scroll position

`TableViewSkinBase.scrollHorizontally` decides whether to scroll by the right edge of the column as if the table was
not scrolled, compared to the width of the table including the vertical scroll bar (`getWidth()` minus the insets). A
column that ends under the vertical scroll bar therefore counts as visible and stays partly hidden, only the last column
fits as the value is clamped to the maximum of the scroll bar. A column which is already visible while scrolled can
still make the table jump. When it scrolls, the column is always moved to the left edge instead of as little as
possible.

Fix: compare with the viewport of the `VirtualFlow`, without the vertical scroll bar, from the current position, and
scroll as little as possible, like the `VirtualFlow` does vertically.

## A horizontal scroll with a fixed cell size skips the next layout of the `VirtualFlow`

With a fixed cell size, `TableViewSkin.horizontalScroll()` and `TreeTableViewSkin.horizontalScroll()` call
`flow.requestCellLayout()` on every horizontal scroll, so the rows show the cells of the newly visible columns.
`VirtualFlow.layoutChildren()` then only requests a layout of its cells and returns early ("not rerun the entire
layout"), skipping any other layout work which is pending at the same time, e.g. a `scrollTo(index)` to a far row,
which only creates the row in the layout. The skipped work only happens in a later layout, which the requested cell
layouts trigger, so a `layout()` right after scrolling to a row and a column does not create the row yet.

Fix: only return early when no other layout work is pending, or request the cell layouts and continue the layout.

## Removing a moved `TreeItem` from its old parent clears its new parent

A `TreeItem` added to another parent stays in the children of its old parent, as `TreeItem` does not remove it there
like a `Parent` does with its children. Removing it from the old parent afterwards sets its parent to `null`, although
it is in the children of the new parent: `updateChildren` calls `updateChildrenParent(removed, null)`, which only checks
`parentLinkCount`, not whether the parent is still the item it was removed from. The item is then in the tree without
a parent, so the `TreeModificationEvent`s of it and its descendants no longer reach the root, and a `TreeView` or
`TreeTableView` (and e.g. extended-table) does not see changes below it.

```java
newParent.getChildren().add(item);
oldParent.getChildren().remove(item); // item.getParent() is null, but newParent contains it
```

Fix: only clear the parent of a removed child when it is still the item it was removed from, or remove the child from
its old parent when it is added to a new one.

## An extractor list stops observing an item that is contained multiple times after one is removed

A list with an extractor (`FXCollections.observableArrayList(item -> new Observable[] {...})`) no longer fires update
changes for an item which was added multiple times and removed once, although it is still contained. A table (and e.g.
the validation of extended-table) therefore does not see changes of that item anymore.

```java
items.addAll(item, item);
items.remove(0);
item.set("value"); // no update change, although items still contains item
```

Fix: only remove the listeners of an item when its last occurrence is removed, e.g. by counting the occurrences.

## The height of a table row is not snapped

`TableRowSkinBase` uses the largest preferred height of its cells as the height of the row, without snapping it, while
it lays out the cells with a snapped height. With a fractional height, e.g. 25.6 px by a `ProgressBarTableCell`, the
cells are 26 px high and the next row paints over their bottom edge, so the outline of a selected cell misses its
bottom line and the row lines look blurred. The same happens with Modena. A fixed cell size in whole pixels avoids it.

Fix: snap the preferred height of the row (`snapSizeY`).

## A click on a column header that hides a popup sorts with any mouse button

`TableColumnHeader` sorts in its `mouseReleasedHandler` without checking the mouse button. Only the static
`popupTriggeredOnMousePressed`, set by the `mousePressedHandler`, prevents that a right click sorts, on platforms where
the popup trigger is the press (Linux and macOS). When the press hides a popup which consumes it (`autoHide` and
`consumeAutoHidingEvents`, the default of a `PopupWindow`), the header only gets the release, so a right click sorts the
column. A middle click always sorts.

Fix: only sort when the released button is the primary button, and the header was pressed before.

## Text in a `ScrollPane` or `TextArea` is blurry when its viewport is transparent

`ScrollPaneSkin` sets `viewRect.setCache(true)`, so the content, including the text of a `TextArea`, is first drawn into
an image (for the scroll optimization of `CacheFilter`). Modena text uses LCD antialiasing, which needs an opaque
surface. `BaseShaderGraphics` still draws LCD glyphs into the transparent image, which become wide, smeared gray ones.
`SWGraphics` draws grayscale glyphs, also into an opaque viewport. A `TextField` does not cache and is sharp. This
affects e.g. the text area cell of extended-table. Reproduced with 26.0.1, 27.0.1.1 and 28-ea+11 on ES2 (Linux).

```java
for (String part : List.of(".scroll-pane", ".viewport", ".content")) {
    textArea.lookup(part).setStyle("-fx-background-color: null;"); // blurry
}
textArea.lookup(".viewport").setCache(false); // sharp
```

The image is also drawn at a fractional position (`CacheFilter.renderCacheToScreen`), which blurs it even with an opaque
background, while `drawString` rounds the position of text. A `TextArea` with a `layoutY` of 10.5 shows it.

An opaque background of the viewport avoids the first one on ES2.

Fix: do not cache a viewport without an opaque background (or use grayscale antialiasing on a surface that is not
opaque), and round the position in `renderCacheToScreen` when the transform is only a translation.

## Table cells subtract their bottom padding twice

`TableCellSkinBase.layoutChildren` lays out the content with `h - getPadding().getBottom()`, although `h` already
excludes the insets. Centered content is therefore half the bottom padding too high, also in a `TreeTableCell`
(`TreeTableCellSkin` calls it). `TableRowSkinBase` aligns cells in rows above 24 px to the top by default. A FIXME in
the code already says that the subtraction is not right, but looks better.

Modena balances this with an asymmetric padding of `.tree-table-cell` (`0.25em 0.166667em 0.083em 0.166667em`), so the
text sits at the height of the arrow, while `.table-cell` has the same padding on all sides (`0.166667em`). Any other
padding set by a theme or application shifts the content, and a skin with the right layout has its content 1 px too low
with the padding of Modena. extended-table, which does not subtract the padding, therefore sets the padding of
`.tree-table-cell` to the one of `.table-cell`.

```java
treeTableCell.setStyle("-fx-alignment: center-left; -fx-padding: 8px;"); // the text is 4 px above the center
```

Fix: pass `h` to `layoutLabelInArea` and use the same padding on all sides for `.tree-table-cell` in Modena. The text of
a `TableCell` moves down by half its bottom padding with it.

## A collapsed root that is not shown still counts as a row

`TreeUtil.updateExpandedItemCount` returns 1 for every collapsed root, also when the root is not shown. A `TreeView` or
`TreeTableView` whose hidden root is collapsed in code therefore has an `expandedItemCount` of 1, although
`getTreeItem(0)` is `null`. A `TreeTableView` then calls the cell value factories with a `null` item in the next layout,
so the usual `data.getValue().getValue()` throws a `NullPointerException`.

```java
treeTableView.setShowRoot(false);
treeTableView.getRoot().setExpanded(false); // getExpandedItemCount() is 1
```

Fix: return 0 for a collapsed root that is not shown.

## The arrow of a tree cell and a tree table row ignores the alignment of its cell

`TableRowSkinBase` puts the disclosure node and the graphic of the `TreeItem` at the top in rows above 24 px, as it only
checks the height of the row (`centreContent`). The text follows the alignment of the cell, so with a centered alignment
the arrow is above it, with Modena by 8 px in a 40 px row.

```java
treeTableView.setFixedCellSize(40);
treeTableCell.setStyle("-fx-alignment: center-left;"); // the text is centered, the arrow is at the top
```

`TreeCellSkin` passes the height of the arrow instead of the one of the cell to `positionInArea`, so the arrow of a
`TreeView` is always at the top, also with the default alignment.

Fix: position the arrow, and the graphic of a tree table row, by the vertical alignment of the cell.

## The height of a cell with a fractional graphic is not snapped

`LabeledSkinBase` and `CheckBoxSkin` use the preferred height of the graphic or the box without snapping it, also for
the height of a `ListCell`, while `VirtualFlow` snaps the position of the cells. The cells have a fractional height, so
they overlap or leave a gap and their lines look blurred.

```java
Region graphic = new Region();
graphic.setMinSize(19.5, 19.5);
listCell.setGraphic(graphic); // the cells are 25.5 px high, at 0 and 26
```

The same with a `CheckBoxListCell`, when the box is fractional and higher than the text. The box of Modena is not higher
than the text at the usual font sizes, the larger box of the theme is. A fixed cell size in whole pixels avoids it.

Fix: snap the preferred height (`snapSizeY`) of the graphic and the box.

## The fixed cell size of a horizontal list is also the height of the cells

`ListCellSkin` returns the fixed cell size as the minimum, preferred and maximum height for both orientations, but it is
the width of the cells of a horizontal `ListView`. With a fixed cell size above the height of the viewport the cells are
higher than it and a vertical scroll bar appears.

```java
listView.setOrientation(Orientation.HORIZONTAL);
listView.setFixedCellSize(100);
listView.setPrefHeight(60); // vertical scroll bar
```

Fix: use the fixed cell size for the height only in a vertical list, for the width in a horizontal one.

## The text of a tree table overlaps the arrow when the tree column is hidden

When the tree column is hidden, `TableRowSkinBase` shows the arrow and the graphic of the `TreeItem` in the first visible
column instead. `TreeTableCellSkin.calculateIndentation` has no such fallback and only indents the cells of the tree
column, so the text of the first column is below the arrow.

```java
treeTableView.setTreeColumn(column);
column.setVisible(false); // the arrow moves to the first visible column, its text is not indented
```

Fix: indent the first visible column in `TreeTableCellSkin` as well, when the tree column is not visible.

## `scrollTo` stops one row before the last row for some heights

`VirtualFlow.adjustPositionToIndex` sets `absoluteOffset` to the start of the row, also beyond the maximum scroll offset.
`adjustPosition` divides it by the scrollable height, so the position is above 1, and setting the position multiplies it
back (`adjustAbsoluteOffset`). The result may be rounded to just below the start of the row, so `computeCurrentIndex`
returns the previous row. It is laid out where the last row belongs and fills the viewport, so the last row gets no cell.

```java
// 100 rows with a height of 24 and a viewport height of 248 (also 185, 192, 218 and 244)
virtualFlow.scrollTo(99); // or scrollToTop(99), shows the rows 88 to 98
virtualFlow.layout();
```

Extended-Table uses `setPosition(1)` for the last row instead.

Fix: limit `absoluteOffset` to the maximum scroll offset (`estimatedSize - viewportLength`) in `adjustPositionToIndex`.

## The text field of an editing tree cell widens the cell

`TextFieldTreeCell` uses the preferred width of its `TextField` (12 columns) as the preferred width of the cell, which
is usually wider than the text. The `TreeView` sizes its cells by the widest one, so starting an edit may show the
horizontal scroll bar, which shortens the viewport and moves the rows, and ending it hides the bar again. The same
happens with Modena.

Fix: base the preferred width of an editing cell on its text (as without editing), not on the column count of the
text field.
