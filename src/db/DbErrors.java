package db;

import java.sql.SQLException;

/** Turns common Oracle and MySQL error codes into messages a human can act on. */
public final class DbErrors {

    private DbErrors() {}

    public static String friendly(SQLException e) {
        switch (e.getErrorCode()) {
            // ---- duplicate key ----
            case 1:        // Oracle ORA-00001
            case 1062:     // MySQL 1062
                return "That key already exists in the database (duplicate value).";
            // ---- CHECK constraint ----
            case 2290:     // Oracle ORA-02290
            case 3819:     // MySQL 3819
                return "A value is out of range: CGPA must be 0-10 and marks 0-100.";
            // ---- foreign key ----
            case 2291:     // Oracle ORA-02291
            case 1452:     // MySQL 1452
                return "The referenced student or course does not exist.";
            // ---- missing table ----
            case 942:      // Oracle ORA-00942
            case 1146:     // MySQL 1146
                return "Table or view not found - did you run the schema.sql script for your database?";
            // ---- login problems ----
            case 1017:     // Oracle ORA-01017
            case 1045:     // MySQL 1045
                return "Wrong database username or password.";
            case 1049:     // MySQL 1049
                return "Database 'studentdb' not found - run sql/mysql/schema.sql first "
                        + "(it creates the database), and check the name in db.url.";
            // ---- cannot reach the server ----
            case 12505:
            case 12514:
            case 12541:
            case 17002:
                return "Cannot reach the Oracle listener - check that the database is running and "
                        + "that db.url has the right host, port and SID / service name.";
            default:
                String state = e.getSQLState();
                if (state != null && state.startsWith("08")) {
                    return "Cannot reach the database server - check that it is running and that "
                            + "the host and port in db.url are right.";
                }
                String m = e.getMessage();
                return m == null ? e.toString() : m.trim();
        }
    }
}
