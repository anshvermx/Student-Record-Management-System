package db;

import model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for the students table. The service layer only talks to
 * this interface, so it does not care whether the data lives in Oracle or
 * MySQL (JdbcStudentDAO) or in memory (InMemoryStudentDAO, used for offline demos).
 */
public interface StudentDAO {

    void insert(Student s) throws SQLException;

    /** @return true if a row was updated, false if the roll number does not exist */
    boolean update(Student s) throws SQLException;

    /** @return true if a row was deleted */
    boolean delete(String rollNo) throws SQLException;

    /** @return the student, or null if not found */
    Student findById(String rollNo) throws SQLException;

    /** @return every student, ordered by roll number */
    List<Student> findAll() throws SQLException;
}
