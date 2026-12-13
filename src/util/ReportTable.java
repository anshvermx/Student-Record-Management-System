package util;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** A query result turned into plain strings so it can be printed as an aligned table. */
public class ReportTable {

    private static final int MAX_CELL = 40;

    private final String[] headers;
    private final List<String[]> rows = new ArrayList<String[]>();
    private String sql;

    public ReportTable(String[] headers) {
        this.headers = headers;
    }

    /** Reads the whole ResultSet (any columns) into a table. */
    public static ReportTable fromResultSet(ResultSet rs, String sql) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        int cols = md.getColumnCount();
        String[] h = new String[cols];
        for (int i = 0; i < cols; i++) {
            h[i] = md.getColumnLabel(i + 1).toUpperCase();
        }
        ReportTable table = new ReportTable(h);
        table.sql = sql;
        while (rs.next()) {
            String[] row = new String[cols];
            for (int i = 0; i < cols; i++) {
                String v = rs.getString(i + 1);
                row[i] = v == null ? "-" : v;
            }
            table.rows.add(row);
        }
        return table;
    }

    public String[] getHeaders() {
        return headers;
    }

    public List<String[]> getRows() {
        return rows;
    }

    public String getSql() {
        return sql;
    }

    public int rowCount() {
        return rows.size();
    }

    public String render() {
        int[] w = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            w[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                w[i] = Math.max(w[i], Math.min(row[i].length(), MAX_CELL));
            }
        }

        StringBuilder sb = new StringBuilder();
        if (sql != null) {
            sb.append("SQL> ").append(sql).append("\n\n");
        }
        int total = 0;
        for (int i = 0; i < headers.length; i++) {
            sb.append(Text.pad(headers[i], w[i])).append("  ");
            total += w[i] + 2;
        }
        sb.append("\n").append(Text.repeat('-', total)).append("\n");
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                sb.append(Text.pad(Text.cut(row[i], MAX_CELL), w[i])).append("  ");
            }
            sb.append("\n");
        }
        sb.append(rows.size()).append(" row(s).\n");
        return sb.toString();
    }
}
