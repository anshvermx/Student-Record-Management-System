package util;

/** Tiny string helpers (kept Java 8 compatible, so no String.repeat). */
public final class Text {

    private Text() {}

    public static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder(Math.max(n, 0));
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }

    /** Right-pad with spaces up to width w. */
    public static String pad(String s, int w) {
        if (s.length() >= w) return s;
        return s + repeat(' ', w - s.length());
    }

    /** Shorten to at most max characters, ending with "..." when cut. */
    public static String cut(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        if (max <= 3) return s.substring(0, max);
        return s.substring(0, max - 3) + "...";
    }
}
