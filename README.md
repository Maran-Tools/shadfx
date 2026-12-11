# ShadFX project

`ShadFX` is a shadcn/ui inspired theme for all JavaFX controls: light and dark colors that follow the color scheme,
derived from your own primary color, rounded or sharp corners, a visible focus ring and a few utility style classes.

| Light                                                                                   | Dark                                                                                  |
|-----------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------|
| ![Examples light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/light.webp)      | ![Examples dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/dark.webp)      |
| ![Colors light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/colors-light.webp) | ![Colors dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/colors-dark.webp) |

<details>
<summary>Themes</summary>

The examples with the palettes of well-known themes, each a few lines of `Palette`.

| Theme      | Light                                                                                           | Dark                                                                                          |
|------------|-------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------|
| Nord       | ![Nord light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/nord-light.webp)             | ![Nord dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/nord-dark.webp)             |
| Catppuccin | ![Catppuccin light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/catppuccin-light.webp) | ![Catppuccin dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/catppuccin-dark.webp) |
| Primer     | ![Primer light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/primer-light.webp)         | ![Primer dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/primer-dark.webp)         |
| Solarized  | ![Solarized light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/solarized-light.webp)   | ![Solarized dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/solarized-dark.webp)   |
| Dracula    | ![Dracula light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/dracula-light.webp)       | ![Dracula dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/dracula-dark.webp)       |
| Maran      | ![Maran light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/maran-light.webp)           | ![Maran dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/maran-dark.webp)           |

</details>

<details>
<summary>Sampler</summary>

The tabs of the [Sampler](#sampler).

| Tab                    | Light                                                                                                               | Dark                                                                                                              |
|------------------------|---------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------|
| Controls               | ![Controls light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/controls-light.webp)                         | ![Controls dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/controls-dark.webp)                         |
| Editors                | ![Editors light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/editors-light.webp)                           | ![Editors dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/editors-dark.webp)                           |
| Virtualized            | ![Virtualized light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/virtualized-light.webp)                   | ![Virtualized dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/virtualized-dark.webp)                   |
| Charts                 | ![Charts light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/charts-light.webp)                             | ![Charts dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/charts-dark.webp)                             |
| Variants               | ![Variants light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/variants-light.webp)                         | ![Variants dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/variants-dark.webp)                         |
| Typography and spacing | ![Typography and spacing light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/typography-spacing-light.webp) | ![Typography and spacing dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/typography-spacing-dark.webp) |
| Libraries              | ![Libraries light](https://github.com/Maran-Tools/shadfx/blob/demo/docs/libraries-light.webp)                       | ![Libraries dark](https://github.com/Maran-Tools/shadfx/blob/demo/docs/libraries-dark.webp)                       |

</details>

## Table of Contents

- [Features](#features)
- [Installation](#installation)
    - [Requirements](#requirements)
    - [Maven](#maven)
    - [Gradle](#gradle)
- [Usage](#usage)
    - [Colors](#colors)
    - [Style classes](#style-classes)
    - [Notes](#notes)
- [Accessibility](#accessibility)
- [Sampler](#sampler)
- [API and Motivation](#api-and-motivation)
- [Acknowledgements](#acknowledgements)

---

## Features

- 🎨 Every JavaFX control styled like shadcn/ui, with the neutral colors and radii of shadcn/ui and Tailwind, in the
  sizes of JavaFX
- 🌗 Light and dark colors that follow the color scheme
- 🖌️ One primary color, or one per color scheme, from which hover, pressed, text and border colors are derived
- 🔲 Rounded or sharp corners
- 🌫️ Shadows of popups and cards, which can be left out
- 📏 Compact, default or spacious padding and gap classes
- ♿ WCAG 2.2 AA (accessibility), also for the derived colors, with a few documented exceptions
- 🧩 Utility style classes for button variants, cards, headings, fonts, colors, padding and gaps

## Installation

### Requirements

| Dependency | Version |
|------------|---------|
| Java       | 25+     |
| JavaFX     | 25+     |

### Maven

```xml
<dependency>
    <groupId>tools.maran</groupId>
    <artifactId>shadfx</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'tools.maran:shadfx:1.0.0'
```

## Usage

The theme is a list of stylesheets, set on the scene. Your own stylesheets go last, so they override the theme.

```java
scene.getStylesheets().setAll(Theme.of(Palette.of()).stylesheets());
// With the application's own stylesheet
scene.getStylesheets().setAll(Theme.of(Palette.of()).stylesheets(App.class.getResource("app.css").toExternalForm()));
```

A `Theme` is immutable, the `with*` methods return a changed copy:

```java
Palette palette = Palette.of(Color.ROYALBLUE).withDestructive(Color.CRIMSON);
// Or the colors of the OS
palette = Palette.of(Platform.getPreferences());
scene.getStylesheets().setAll(Theme.of(palette)
        .withCorners(Corners.SHARP)
        .withSpacing(Spacing.COMPACT)
        .withFontSize(15)
        .stylesheets());
```

Popups and the `card` have a shadow, like shadcn/ui. The shadows are stylesheets of their own, leave them out for a flat
look:

```java
scene.getStylesheets().setAll(Theme.of(Palette.of()).withEffects(false).stylesheets());
```

The font size of the scene defaults to the one of the platform. The controls and classes are sized in `em`, so they
follow it.

### Colors

The default colors are the shadcn/ui neutral colors. Pass a `Palette` with your primary color to derive every other
color from it, and set more colors per color scheme if needed.

Any opaque colors are accepted, and the derived ones are as readable as they allow. They meet WCAG AA when the
foreground has a contrast of at least 6:1 on the background. 

Use `checked()` to check a palette. It throws an `IllegalArgumentException` if the palette does not meet WCAG AA.

Set the stylesheets again to change the colors at runtime.

```java
scene.getStylesheets().setAll(Theme.of(Palette.of(Color.ROYALBLUE)).stylesheets());
// The default colors, to change only some of them
scene.getStylesheets().setAll(Theme.of(Palette.of().withDestructive(Color.CRIMSON)).stylesheets());

Palette palette = Palette.of(Color.TEAL, Color.LIGHTSEAGREEN)
        .withBackground(Color.WHITE, Color.BLACK)
        .withForeground(Color.BLACK, Color.WHITE)
        .withDestructive(Color.CRIMSON);

Theme theme = Theme.of(palette).withCorners(Corners.SHARP);
scene.getStylesheets().setAll(theme.stylesheets());
// Another palette, keeping the other settings of the theme
scene.getStylesheets().setAll(theme.withPalette(palette.withPrimary(Color.ROYALBLUE)).stylesheets());

scene.getStylesheets().setAll(Theme.of(Palette.of(primary).withForeground(foreground).checked()).stylesheets());
```

`Palette.of(Platform.Preferences)` takes the colors of the OS: its accent color as the primary, its background and
foreground in its current color scheme. Create it again when the preferences change, e.g. the color scheme:

```java
Platform.Preferences preferences = Platform.getPreferences();
Runnable applyTheme = () -> scene.getStylesheets().setAll(Theme.of(Palette.of(preferences)).stylesheets());
applyTheme.run();
preferences.addListener((InvalidationListener) _ -> applyTheme.run());
```

Every looked-up color, e.g. `-primary` or the chart colors `-chart-1` - `-chart-8`, can be overridden in your own
stylesheet, per color scheme with `@media (prefers-color-scheme: ...)`.

```css
@media (prefers-color-scheme: light) {
    .root {
        -primary: royalblue;
        -primary-hover: #3759bf;
        -primary-armed: #2e4a9d;
        -primary-foreground: white;
        -primary-text: #3656b6;
        -primary-edge: royalblue;
    }
}
```

### Style classes

| Class                                                     | Effect                                                                               |
|-----------------------------------------------------------|--------------------------------------------------------------------------------------|
| `primary`, `secondary`, `outline`, `ghost`, `destructive` | Variants of a `Button`, `MenuButton` or `SplitMenuButton` (`outline` is the default) |
| `ghost`                                                   | A `ToggleButton` that is transparent until selected                                  |
| `button-group`                                            | Joins the buttons of an `HBox`, with one border between them                         |
| `card`                                                    | Card of shadcn/ui on a pane, padded like `p-6`                                       |
| `bordered`                                                | Lines between the rows of a list or tree view, the columns of a (tree) table view    |
| `striped`                                                 | Every second row of a list, tree, table or tree table view in another background     |
| `h1` - `h6`, `small`                                      | Heading font sizes, a smaller text                                                   |
| `bold`, `italic`, `underline`                             | Font weight, style and underline                                                     |
| `monospace`                                               | Monospace font family                                                                |
| `p-0` - `p-8`                                             | Padding of 0 to 2 em in steps of 0.25 em, scaled by the `Spacing`                    |
| `gap-0` - `gap-8`                                         | Spacing of a box, gaps of a grid, flow or tile pane, like the padding                |
| `primary`, `muted`, `destructive`                         | Text fill and `-fx-color` of labels, texts and icons                                 |

Each class is a constant of `Styles`, e.g. `Styles.OUTLINE` or `Styles.P_4`:

```java
button.getStyleClass().add(Styles.OUTLINE);
```

The utility classes are stylesheets of their own. Leave them out when they would style classes of your application with
the same name:

```java
scene.getStylesheets().setAll(Theme.of(palette).withUtilities(false).stylesheets());
```

The `Spacing` scales the padding and gap classes and the padding of the `card`: `COMPACT` halves them, `SPACIOUS`
makes them one and a half times as large. The sizes are in `em` of the node's own font, so they grow with the font size
of the scene. Put them on the container and the heading classes on its labels, as `p-4` on an `h1` is 2.25 times as
large.

### Notes

- A `Dialog` without an owner needs the stylesheets on its own scene, `dialog.getDialogPane().getScene()`
- The focus ring is drawn outside the control, so give the content of a container that clips, e.g. a `ScrollPane`,
  a padding
- The theme is a scene stylesheet, so it wins over values set in code and over the user agent stylesheet of a custom
  control

## Accessibility

Meets WCAG 2.2 AA in what a theme decides: text and non-text contrast, a visible focus and 24 px pointer targets, also
for the colors derived from any `Palette` that passes `checked()`.

<details>
<summary>Exceptions</summary>

- 2.5.8 Target Size: scroll bars are 16 px wide, like on the desktop. List and tree cells have no minimum height, to
  keep the fixed cell size of the application
- 1.4.11 Non-text Contrast: a selected row without focus and the focused one of several selected rows are only filled
- 1.4.13 Content on Hover or Focus: a tooltip cannot be hovered
- 2.4.7 Focus Visible: custom menu items show no keyboard focus, and after a click the focus is not visible on selected
  rows, as JavaFX sets no `:focus-visible` there

</details>

<details>
<summary>Differences from shadcn/ui</summary>

- Stronger hover and pressed states, shadcn/ui has weak hovers and no pressed color
- Buttons are outlined, only the default button is filled with the primary, as on the desktop
- The primary fills selected toggle buttons, focused menu items and the slider thumb, and underlines the selected tab.
  The floating tab pane (`TabPane.STYLE_CLASS_FLOATING`) has the tabs of shadcn/ui
- Controls keep the sizes of JavaFX, and its look for table headers, charts, the date picker and the titled pane
- Headings only set the font size, no weight

</details>

## Sampler

The sampler is in the tests and shows every JavaFX control and style class, with the palette presets, Modena to
compare, the color scheme, colors, corners, spacing, font size, effects and style classes switchable at runtime, as well
as the disabled state and the selection modes.

Launch the class `tools.maran.shadfx.manual.Sampler` located in the tests.

## API and Motivation

### Motivation

Over the years I built a robust stylesheet for one project, improved it over and over and eventually used it in other
projects too (with other colors).

This year, I finally reworked it to follow shadcn/ui and Tailwind with sensible defaults and WCAG in mind.
Turns out there was much more to do than I originally thought.

Now, only the primary color is needed, everything else is derived from it and stays accessible.
Corners, spacing and the font size can be changed.
`ShadFX` only overrides what Modena needs changed, so all controls keep their JavaFX behavior and sizes.

### API

Details about the API naming and changelog.

#### Naming

- `Theme.of(Palette)` creates the theme, the `with*` methods change it and `stylesheets(String... own)` returns the
  stylesheets, your own last
- `Palette.of()` has the default colors, `Palette.of(Color)` derives them from your primary, `Palette.of(Color, Color)`
  from one per color scheme and `Palette.of(Platform.Preferences)` takes the ones of the OS. The `with*` methods set
  more colors, one color for both schemes or two for light and dark
- `Corners`, `Spacing` and `Styles` hold the corners, the spacing presets and the style classes, e.g. `Styles.P_4`
- Looked-up colors follow shadcn/ui, e.g. `-primary`, `-primary-foreground` (the text on it) and `-primary-hover`

#### Changelog

##### Version 1.0.0

- Initial release

## Acknowledgements

This project is inspired by [shadcn/ui](https://ui.shadcn.com) and uses its colors, sizes and radii as well as colors
of [Tailwind CSS](https://tailwindcss.com), both licensed under the MIT License.

See also: [shadcn/ui License](https://github.com/shadcn-ui/ui/blob/main/LICENSE.md),
[Tailwind CSS License](https://github.com/tailwindlabs/tailwindcss/blob/main/LICENSE)
