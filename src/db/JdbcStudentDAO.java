package db;

import model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation, used for both Oracle and MySQL (these statements are
 * plain standard SQL). Every statement is a PreparedStatement with ?
 * placeholders (never string concatenation), which prevents SQL injection.
 * The connection uses auto-commit, so each statement is its own transaction.
 */
public class JdbcStudentDAO implements StudentDAO {

    private static final String INSERT =
            "INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE students SET name = ?, email = ?, branch = ?, cgpa = ? WHERE roll_no = ?";
    private static final String DELETE =
            "DELETE FROM students WHERE roll_no = ?";
    private static final String SELECT_ONE =
            "SELECT roll_no, name, email, branch, cgpa FROM students WHERE roll_no = ?";
    private static final String SELECT_ALL =
            "SELECT roll_no, name, email, branch, cgpa FROM students ORDER BY roll_no";

    @Override
    public void insert(Student s) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(INSERT)) {
            ps.setString(1, s.getRollNo());
            ps.setString(2, s.getName());
            setNullableString(ps, 3, s.getEmail());
            ps.setString(4, s.getBranch());
            ps.setDouble(5, s.getCgpa());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean update(Student s) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setString(1, s.getName());
            setNullableString(ps, 2, s.getEmail());
            ps.setString(3, s.getBranch());
            ps.setDouble(4, s.getCgpa());
            ps.setString(5, s.getRollNo());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(String rollNo) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setString(1, rollNo);
            return ps.executeUpdate() > 0;     // enrollments go too (ON DELETE CASCADE)
        }
    }

    @Override
    public Student findById(String rollNo) throws SQLException {
        Connection c = DBConnection.getConnection();
        try (PreparedStatement ps = c.prepareStatement(SELECT_ONE)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    @Override
    public List<Student> findAll() throws SQLException {
        Connection c = DBConnection.getConnection();
        List<Student> out = new ArrayList<Student>();
        try (PreparedStatement ps = c.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(map(rs));
            }
        }
        return out;
    }

    private static Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("roll_no"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("branch"),
                rs.getDouble("cgpa"));
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }
}
