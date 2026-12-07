package util;

/** Escapes Java strings for safe inclusion inside JSON string values. */
public final class JsonEscaper {
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private JsonEscaper() {}

    public static String escape(String value) {
        if (value == null) return "";
        StringBuilder escaped = new StringBuilder(value.length() + 16);
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (character < 0x20) {
                        escaped.append("\\u");
                        escaped.append(HEX[(character >>> 12) & 0xF]);
                        escaped.append(HEX[(character >>> 8) & 0xF]);
                        escaped.append(HEX[(character >>> 4) & 0xF]);
                        escaped.append(HEX[character & 0xF]);
                    } else {
                        escaped.append(character);
                    }
                }
            }
        }
        return escaped.toString();
    }
}
