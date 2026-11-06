package tools.maran.shadfx.manual;

/// Launches the [SamplerApp] application.
///
/// @author Marius Hanl
public class Sampler {

    /// The stylesheet of the sampler itself, after the theme.
    static final String STYLESHEET = Sampler.class.getResource("sampler.css").toExternalForm();
    /// The fixed cell sizes of the views, for [Option#FIXED_CELL_SIZE].
    static final String FIXED_CELL_SIZE_STYLESHEET = Sampler.class.getResource("fixed-cell-size.css").toExternalForm();
    /// The theme colors the sampler stylesheet uses, for Modena.
    static final String MODENA_STYLESHEET = Sampler.class.getResource("sampler-modena.css").toExternalForm();

    static void main() {
        SamplerApp.main();
    }
}
