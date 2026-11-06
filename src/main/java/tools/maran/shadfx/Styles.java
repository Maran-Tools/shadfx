package tools.maran.shadfx;

/// The style classes of the theme, see [Theme#withUtilities(boolean)].
///
/// ```java
/// button.getStyleClass().add(Styles.OUTLINE);
/// ```
///
/// @author Marius Hanl
public final class Styles {

    /// Joins the buttons of an `HBox`, with one border between them.
    public static final String BUTTON_GROUP = "button-group";

    /// The primary variant of a button, menu button or split menu button, filled like the default button, or the primary color of a
    /// label, text or icon.
    public static final String PRIMARY = "primary";
    /// The secondary variant of a button, menu button or split menu button.
    public static final String SECONDARY = "secondary";
    /// The outline variant of a button, menu button or split menu button, the default, also for the default button.
    public static final String OUTLINE = "outline";
    /// The ghost variant of a button, menu button or split menu button, or a toggle button that is transparent until selected.
    public static final String GHOST = "ghost";
    /// The destructive variant of a button, menu button or split menu button, or the destructive color of a label, text or icon.
    public static final String DESTRUCTIVE = "destructive";
    /// The muted color of a label, text or icon.
    public static final String MUTED = "muted";
    /// The card of shadcn/ui on a pane.
    public static final String CARD = "card";
    /// Lines between the rows of a list or tree view and the columns of a table or tree table view.
    public static final String BORDERED = "bordered";
    /// Every second row of a list, tree, table or tree table view in another background.
    public static final String STRIPED = "striped";

    /// Font size of a level 1 heading, 2.25em, text-4xl of Tailwind.
    public static final String H1 = "h1";
    /// Font size of a level 2 heading, 1.875em, text-3xl of Tailwind.
    public static final String H2 = "h2";
    /// Font size of a level 3 heading, 1.5em, text-2xl of Tailwind.
    public static final String H3 = "h3";
    /// Font size of a level 4 heading, 1.25em, text-xl of Tailwind.
    public static final String H4 = "h4";
    /// Font size of a level 5 heading, 1.125em, text-lg of Tailwind.
    public static final String H5 = "h5";
    /// Font size of a level 6 heading, 1em, text-base of Tailwind.
    public static final String H6 = "h6";
    /// A smaller text.
    public static final String SMALL = "small";
    /// Bold font weight.
    public static final String BOLD = "bold";
    /// Italic font style.
    public static final String ITALIC = "italic";
    /// Underlined text.
    public static final String UNDERLINE = "underline";
    /// Monospace font family.
    public static final String MONOSPACE = "monospace";

    /// No padding.
    public static final String P_0 = "p-0";
    /// Padding of 0.25em, scaled by the [Spacing].
    public static final String P_1 = "p-1";
    /// Padding of 0.5em, scaled by the [Spacing].
    public static final String P_2 = "p-2";
    /// Padding of 0.75em, scaled by the [Spacing].
    public static final String P_3 = "p-3";
    /// Padding of 1em, scaled by the [Spacing].
    public static final String P_4 = "p-4";
    /// Padding of 1.25em, scaled by the [Spacing].
    public static final String P_5 = "p-5";
    /// Padding of 1.5em, scaled by the [Spacing].
    public static final String P_6 = "p-6";
    /// Padding of 1.75em, scaled by the [Spacing].
    public static final String P_7 = "p-7";
    /// Padding of 2em, scaled by the [Spacing].
    public static final String P_8 = "p-8";
    /// No gap in a box, grid, flow or tile pane.
    public static final String GAP_0 = "gap-0";
    /// Gap of 0.25em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_1 = "gap-1";
    /// Gap of 0.5em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_2 = "gap-2";
    /// Gap of 0.75em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_3 = "gap-3";
    /// Gap of 1em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_4 = "gap-4";
    /// Gap of 1.25em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_5 = "gap-5";
    /// Gap of 1.5em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_6 = "gap-6";
    /// Gap of 1.75em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_7 = "gap-7";
    /// Gap of 2em in a box, grid, flow or tile pane, scaled by the [Spacing].
    public static final String GAP_8 = "gap-8";

    private Styles() {
    }
}
