package db;

import util.ReportTable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * The SQL side of the project: joins, GROUP BY / HAVING, subqueries and a view.
 * Each report returns a ReportTable that also remembers the SQL that produced
 * it, so the program can show the query next to its result (handy in a viva).
 *
 * The queries are standard SQL that runs on both Oracle and MySQL. Only the
 * "top N rows" report differs (ROWNUM on Oracle, LIMIT on MySQL), and NULL
 * marks are sorted last with a CASE expression because MySQL has no NULLS LAST.
 */
public class ReportDAO {

    /** 1. Top N students by CGPA (ROWNUM on Oracle, LIMIT on MySQL). */
    public ReportTable topStudents(int n) throws SQLException {
        if (DBConnection.getDialect() == Dialect.MYSQL) {
            return run("SELECT roll_no, name, branch, cgpa FROM students "
                    + "ORDER BY cgpa DESC, roll_no LIMIT ?", n);
        }
        return run("SELECT * FROM (SELECT roll_no, name, branch, cgpa FROM students "
                + "ORDER BY cgpa DESC, roll_no) WHERE ROWNUM <= ?", n);
    }

    /** 2. Average marks per course (LEFT JOIN + GROUP BY + aggregates). */
    public ReportTable courseAverages() throws SQLException {
        return run("SELECT c.course_id, c.course_name, COUNT(e.enroll_id) AS enrolled, "
                + "ROUND(AVG(e.marks), 2) AS avg_marks, MAX(e.marks) AS highest "
                + "FROM courses c LEFT JOIN enrollments e ON e.course_id = c.course_id "
                + "GROUP BY c.course_id, c.course_name ORDER BY c.course_id");
    }

    /** 3. Students enrolled in one course (JOIN). */
    public ReportTable studentsInCourse(String courseId) throws SQLException {
        return run("SELECT s.roll_no, s.name, s.branch, e.marks "
                + "FROM enrollments e JOIN students s ON s.roll_no = e.roll_no "
                + "WHERE e.course_id = ? "
                + "ORDER BY CASE WHEN e.marks IS NULL THEN 1 ELSE 0 END, e.marks DESC, s.roll_no", courseId);
    }

    /** 4. Branch summary, only branches with at least minStudents (GROUP BY + HAVING). */
    public ReportTable branchSummary(int minStudents) throws SQLException {
        return run("SELECT branch, COUNT(*) AS students, ROUND(AVG(cgpa), 2) AS avg_cgpa, "
                + "MAX(cgpa) AS best_cgpa FROM students GROUP BY branch "
                + "HAVING COUNT(*) >= ? ORDER BY avg_cgpa DESC", minStudents);
    }

    /** 5. Students above the overall average CGPA (scalar subquery). */
    public ReportTable aboveAverage() throws SQLException {
        return run("SELECT roll_no, name, branch, cgpa FROM students "
                + "WHERE cgpa > (SELECT AVG(cgpa) FROM students) ORDER BY cgpa DESC");
    }

    /** 6. One student's transcript (three-table JOIN). */
    public ReportTable transcript(String rollNo) throws SQLException {
        return run("SELECT c.course_id, c.course_name, c.credits, e.marks "
                + "FROM students s JOIN enrollments e ON e.roll_no = s.roll_no "
                + "JOIN courses c ON c.course_id = e.course_id "
                + "WHERE s.roll_no = ? ORDER BY c.course_id", rollNo);
    }

    /** 7. Everyone's performance summary, read from the view created in schema.sql. */
    public ReportTable performanceView() throws SQLException {
        return run("SELECT roll_no, name, branch, cgpa, courses_taken, avg_marks "
                + "FROM v_student_performance "
                + "ORDER BY CASE WHEN avg_marks IS NULL THEN 1 ELSE 0 END, avg_marks DESC, roll_no");
    }

    private ReportTable run(String sql, Object... params) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return ReportTable.fromResultSet(rs, sql);
            }
        }
    }
}
