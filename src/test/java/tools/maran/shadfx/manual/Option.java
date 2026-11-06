package tools.maran.shadfx.manual;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/// The settings of the shown tab, independent of the theme. A tab only offers the ones its samples use.
///
/// @author Marius Hanl
enum Option {

    DISABLED("Disabled"),
    MULTIPLE_SELECTION("Multiple selection"),
    /// Whether the tables and tree tables select cells instead of rows.
    CELL_SELECTION("Cell selection"),
    /// Active by default, as apps set a fixed cell size.
    FIXED_CELL_SIZE("Fixed cell size"),
    // Without them the extended tables only have the theme and their own stylesheets. The later ones win.
    HIGHLIGHT_FIXED("Highlight fixed columns", "fixed.css"),
    HIGHLIGHT_EDITABLE("Highlight editable cells", "editable.css"),
    HIGHLIGHT_INVALID("Highlight invalid cells", "invalid.css"),
    HIGHLIGHT_EDITING("Highlight editing cell", "editing.css");

    static {
        FIXED_CELL_SIZE.active.set(true);
    }

    private final String name;
    private final String stylesheet;
    private final BooleanProperty active = new SimpleBooleanProperty();

    Option(String name) {
        this(name, null);
    }

    Option(String name, String stylesheet) {
        this.name = name;
        this.stylesheet = stylesheet;
    }

    BooleanProperty activeProperty() {
        return active;
    }

    /// The url of the stylesheet an app would add for an extended table, `null` if the option is none of its highlights.
    String stylesheet() {
        return stylesheet == null ? null
                : Option.class.getResource("extendedtable/" + stylesheet).toExternalForm();
    }

    @Override
    public String toString() {
        return name;
    }
}
