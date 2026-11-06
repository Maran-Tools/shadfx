package tools.maran.shadfx;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import javafx.css.CssParser;
import javafx.css.Declaration;
import javafx.css.ParsedValue;
import javafx.css.Rule;
import javafx.css.Selector;
import javafx.css.Stylesheet;
import javafx.scene.control.Control;
import javafx.scene.paint.Color;

/// Reads stylesheets with the CSS parser of JavaFX.
///
/// @author Marius Hanl
final class Css {

    private static final Selector ROOT = Selector.createSelector(".root");

    private Css() {
    }

    /// A stylesheet of the theme, a URL or a generated data URL.
    static Stylesheet load(String stylesheet) {
        if (stylesheet.startsWith("data:")) {
            return parse(decode(stylesheet));
        }
        try {
            return parse(URI.create(stylesheet).toURL());
        } catch (MalformedURLException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String decode(String dataUrl) {
        return new String(Base64.getDecoder().decode(dataUrl.substring(dataUrl.indexOf(',') + 1)),
                StandardCharsets.UTF_8);
    }

    static Set<String> lookups(Stylesheet stylesheet) {
        Set<String> names = new TreeSet<>();
        stylesheet.getRules().forEach(rule -> rule.getDeclarations()
                .forEach(declaration -> lookups(declaration.getParsedValue(), names)));
        return names;
    }

    static Stylesheet modena() {
        return parse(Control.class.getResource("/com/sun/javafx/scene/control/skin/modena/modena.css"));
    }

    static Stylesheet parse(URL url) {
        try {
            return new CssParser().parse(url);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static Stylesheet parse(String css) {
        try {
            return new CssParser().parse(null, css);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static Set<String> properties(Stylesheet stylesheet) {
        return names(stylesheet.getRules().stream());
    }

    /// The colors of each `.root` rule, the parser keeps the names in lower case.
    static List<Map<String, Color>> rootColors(Stylesheet stylesheet) {
        return roots(stylesheet).map(rule -> {
            Map<String, Color> colors = new HashMap<>();
            for (Declaration declaration : rule.getDeclarations()) {
                if (declaration.getParsedValue().getValue() instanceof Color color) {
                    colors.put(declaration.getProperty(), color);
                }
            }
            return colors;
        }).toList();
    }

    /// The properties declared in the `.root` rules, also those in a media query.
    static Set<String> rootProperties(Stylesheet stylesheet) {
        return names(roots(stylesheet));
    }

    static Set<String> styleClasses(Stylesheet stylesheet) {
        Set<String> styleClasses = new TreeSet<>();
        stylesheet.getRules().forEach(rule -> rule.getSelectors()
                .forEach(selector -> styleClasses.addAll(selector.getStyleClassNames())));
        return styleClasses;
    }

    /// The parser also takes an unknown identifier like `center` as a lookup, a looked-up color starts with `-`.
    private static void lookups(Object value, Set<String> names) {
        switch (value) {
            case ParsedValue<?, ?> parsed when parsed.getValue() instanceof String name -> {
                if (parsed.isContainsLookups() && name.startsWith("-")) {
                    names.add(name);
                }
            }
            case ParsedValue<?, ?> parsed -> lookups(parsed.getValue(), names);
            case Object[] values -> Stream.of(values).forEach(nested -> lookups(nested, names));
            case null, default -> {
            }
        }
    }

    private static Set<String> names(Stream<Rule> rules) {
        Set<String> names = new TreeSet<>();
        rules.forEach(rule -> rule.getDeclarations().forEach(declaration -> names.add(declaration.getProperty())));
        return names;
    }

    private static Stream<Rule> roots(Stylesheet stylesheet) {
        return stylesheet.getRules().stream().filter(rule -> rule.getSelectors().contains(ROOT));
    }
}
