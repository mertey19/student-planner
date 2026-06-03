package com.ohmmycode.deadlinemanager.ui;

import javafx.css.CssParser;
import javafx.css.Stylesheet;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Parses app.css with the real JavaFX CSS parser (no Stage/Toolkit required) to guard against
 * syntax errors. The parser skips a malformed rule and everything after it, so verifying that
 * rules from the start, middle and very end of the file are all present confirms it parsed fully.
 */
class CssSanityTest {

    @Test
    void stylesheetParsesFully() throws Exception {
        URL url = getClass().getResource("/styles/app.css");
        assertNotNull(url, "app.css must be on the classpath");

        Stylesheet stylesheet = new CssParser().parse(url);
        assertNotNull(stylesheet, "parser returned null");

        var rules = stylesheet.getRules();
        assertTrue(rules.size() >= 60, "expected the full stylesheet to parse, got only " + rules.size() + " rules");

        String selectors = rules.stream()
                .flatMap(rule -> rule.getSelectors().stream())
                .map(Object::toString)
                .collect(Collectors.joining(" "));

        // sampled from the top, middle and bottom of the file
        assertTrue(selectors.contains("nav-button"), "early rules missing");
        assertTrue(selectors.contains("primary-button"), "mid rules missing");
        assertTrue(selectors.contains("dialog-pane"), "trailing rules missing — a rule before it likely failed to parse");
    }
}
