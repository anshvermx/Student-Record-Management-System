package db;

/**
 * The two SQL dialects the project supports. Almost every statement is plain
 * standard SQL; the dialect only matters for the few places where Oracle and
 * MySQL differ (top-N rows and generating enrollment ids).
 */
public enum Dialect {

    ORACLE("Oracle"),
    MYSQL("MySQL");

    private final String label;

    Dialect(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Works it out from the JDBC URL unless an explicit db.dialect value is given. */
    public static Dialect detect(String url, String override) {
        if (override != null && !override.isEmpty()) {
            if (override.equalsIgnoreCase("mysql")) return MYSQL;
            if (override.equalsIgnoreCase("oracle")) return ORACLE;
            throw new IllegalArgumentException("db.dialect must be 'oracle' or 'mysql', not '" + override + "'");
        }
        if (url.startsWith("jdbc:mysql:") || url.startsWith("jdbc:mariadb:")) return MYSQL;
        return ORACLE;
    }
}
