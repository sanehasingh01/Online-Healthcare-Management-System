package tests;

import util.JsonEscaper;

/** Checks JSON escaping for quotes, slashes, and control characters. */
public final class JsonEscaperTest {
    private JsonEscaperTest() {}

    public static void main(String[] args) {
        int checks = 0;
        check("".equals(JsonEscaper.escape(null)), "null becomes an empty JSON value string");
        checks++;
        check("\\\" \\\\ \\b \\f \\n \\r \\t".equals(
                JsonEscaper.escape("\" \\ \b \f \n \r \t")), "special characters are escaped");
        checks++;
        check("\\u0000\\u0001\\u001f".equals(
                JsonEscaper.escape("\u0000\u0001\u001f")), "remaining control characters use unicode escapes");
        checks++;
        check("doctor — cardiology".equals(
                JsonEscaper.escape("doctor — cardiology")), "ordinary Unicode is preserved");
        checks++;
        System.out.println("JsonEscaper checks passed: " + checks);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("Failed: " + message);
    }
}
