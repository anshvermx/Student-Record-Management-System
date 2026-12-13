package db;

import util.ReportTable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/** Courses and enrollments (the other two tables). Needs a real database, not offline mode. */
public class EnrollmentDAO {

    public void addCourse(String courseId, String name, int credits) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO courses (course_id, course_name, credits) VALUES (?, ?, ?)")) {
            ps.setString(1, courseId);
            ps.setString(2, name);
            ps.setInt(3, credits);
            ps.executeUpdate();
        }
    }

    /** marks may be null (enrolled, not graded yet). */
    public void enroll(String rollNo, String courseId, Double marks) throws SQLException {
        Connection c = DBConnection.getConnection();
        // Oracle numbers rows with a sequence; MySQL does it with AUTO_INCREMENT.
        String sql = DBConnection.getDialect() == Dialect.MYSQL
                ? "INSERT INTO enrollments (roll_no, course_id, marks) VALUES (?, ?, ?)"
                : "INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) "
                        + "VALUES (enroll_seq.NEXTVAL, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            ps.setString(2, courseId);
            if (marks == null) {
                ps.setNull(3, Types.NUMERIC);
            } else {
                ps.setDouble(3, marks.doubleValue());
            }
            ps.executeUpdate();
        }
    }

    /** @return true if that student is enrolled in that course (and was updated) */
    public boolean updateMarks(String rollNo, String courseId, double marks) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE enrollments SET marks = ? WHERE roll_no = ? AND course_id = ?")) {
            ps.setDouble(1, marks);
            ps.setString(2, rollNo);
            ps.setString(3, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    public ReportTable listCourses() throws SQLException {
        String sql = "SELECT c.course_id, c.course_name, c.credits, COUNT(e.enroll_id) AS enrolled "
                + "FROM courses c LEFT JOIN enrollments e ON e.course_id = c.course_id "
                + "GROUP BY c.course_id, c.course_name, c.credits ORDER BY c.course_id";
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return ReportTable.fromResultSet(rs, sql);
        }
    }
}
