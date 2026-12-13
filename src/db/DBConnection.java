package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens (and reuses) one JDBC connection to Oracle or MySQL.
 *
 * Settings are looked up in this order, so nothing secret is ever hard-coded:
 *   1. Java system property   -Ddb.url=... -Ddb.user=... -Ddb.password=...
 *   2. Environment variable   DB_URL, DB_USER, DB_PASSWORD
 *   3. db.properties file in the folder you run the program from
 *
 * The database type (Oracle or MySQL) is detected from the start of db.url.
 */
public final class DBConnection {

    private static Connection connection;
    private static Dialect dialect = Dialect.ORACLE;

    private DBConnection() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }

        Properties file = loadPropertiesFile();
        String url = setting("db.url", "DB_URL", file);
        String user = setting("db.user", "DB_USER", file);
        String password = setting("db.password", "DB_PASSWORD", file);

        if (url == null || user == null || password == null) {
            throw new SQLException("Database settings missing. Copy db.properties.example to "
                    + "db.properties and fill in db.url, db.user and db.password.");
        }

        Dialect detected;
        try {
            detected = Dialect.detect(url, setting("db.dialect", "DB_DIALECT", file));
        } catch (IllegalArgumentException e) {
            throw new SQLException(e.getMessage());
        }

        if (url.startsWith("jdbc:oracle:")) {
            requireDriver("oracle.jdbc.OracleDriver", "Oracle JDBC driver not found. Put ojdbc8.jar "
                    + "(or ojdbc6.jar for Oracle 11g) in the lib folder - see README.md.");
        } else if (url.startsWith("jdbc:mysql:")) {
            requireDriver("com.mysql.cj.jdbc.Driver", "MySQL JDBC driver not found. Put "
                    + "mysql-connector-j-x.y.z.jar in the lib folder - see README.md.");
        }

        DriverManager.setLoginTimeout(10);
        connection = DriverManager.getConnection(url, user, password);
        dialect = detected;
        return connection;
    }

    /** Which SQL dialect the current connection speaks (connects first if needed). */
    public static synchronized Dialect getDialect() throws SQLException {
        getConnection();
        return dialect;
    }

    public static synchronized void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // nothing useful to do while shutting down
            }
            connection = null;
        }
    }

    private static void requireDriver(String className, String message) throws SQLException {
        try {
            Class.forName(className);
        } catch (ClassNotFoundException e) {
            throw new SQLException(message);
        }
    }

    private static String setting(String propertyKey, String envKey, Properties file) {
        String v = System.getProperty(propertyKey);
        if (v == null) v = System.getenv(envKey);
        if (v == null) v = file.getProperty(propertyKey);
        return v == null ? null : v.trim();
    }

    private static Properties loadPropertiesFile() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            // no file: fall back to system properties / environment variables only
        }
        return p;
    }
}
