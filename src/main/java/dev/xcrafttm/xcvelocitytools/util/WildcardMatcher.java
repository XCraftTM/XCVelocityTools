package dev.xcrafttm.xcvelocitytools.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

public final class WildcardMatcher {

    private WildcardMatcher() {
    }

    public static Pattern compile(String glob, boolean ignoreCase) {
        StringBuilder regex = new StringBuilder("^");
        StringBuilder literal = new StringBuilder();
        for (int i = 0; i < glob.length(); i++) {
            char ch = glob.charAt(i);
            if (ch == '*' || ch == '?') {
                if (!literal.isEmpty()) {
                    regex.append(Pattern.quote(literal.toString()));
                    literal.setLength(0);
                }
                regex.append(ch == '*' ? ".*" : ".");
            } else {
                literal.append(ch);
            }
        }
        if (!literal.isEmpty()) {
            regex.append(Pattern.quote(literal.toString()));
        }
        regex.append("$");

        int flags = ignoreCase ? (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE) : 0;
        return Pattern.compile(regex.toString(), flags);
    }

    public static List<Pattern> compileAll(Collection<String> globs, boolean ignoreCase) {
        List<Pattern> compiled = new ArrayList<>();
        if (globs == null) {
            return compiled;
        }
        for (String glob : globs) {
            if (glob != null && !glob.isBlank()) {
                compiled.add(compile(glob.trim(), ignoreCase));
            }
        }
        return compiled;
    }

    public static boolean matchesAny(List<Pattern> patterns, String value) {
        if (value == null || patterns == null || patterns.isEmpty()) {
            return false;
        }
        for (Pattern pattern : patterns) {
            if (pattern.matcher(value).matches()) {
                return true;
            }
        }
        return false;
    }
}
