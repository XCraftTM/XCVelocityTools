package dev.xcrafttm.xcvelocitytools.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class WildcardMatcherTest {

    @Test
    void matchesWildcardsAndEscapesRegexChars() {
        List<Pattern> patterns = WildcardMatcher.compileAll(List.of("*.xcrafttm.dev", "play.example.com", "10.0.?.1"), true);
        assertTrue(WildcardMatcher.matchesAny(patterns, "mc.xcrafttm.dev"));
        assertTrue(WildcardMatcher.matchesAny(patterns, "MC.XCRAFTTM.DEV"));
        assertTrue(WildcardMatcher.matchesAny(patterns, "play.example.com"));
        assertTrue(WildcardMatcher.matchesAny(patterns, "10.0.5.1"));
        assertFalse(WildcardMatcher.matchesAny(patterns, "playXexampleXcom"));
        assertFalse(WildcardMatcher.matchesAny(patterns, "10.0.55.1"));
    }

    @Test
    void respectsCaseSensitivity() {
        List<Pattern> patterns = WildcardMatcher.compileAll(List.of("Exact.Host"), false);
        assertTrue(WildcardMatcher.matchesAny(patterns, "Exact.Host"));
        assertFalse(WildcardMatcher.matchesAny(patterns, "exact.host"));
    }
}
