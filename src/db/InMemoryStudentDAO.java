package db;

import model.Student;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Stand-in "database" that keeps rows in a HashMap. It lets you demo and test
 * the AVL part of the project on a machine with no database (run with --offline).
 * It mimics a real database's duplicate-key behaviour by throwing error code 1.
 */
public class InMemoryStudentDAO implements StudentDAO {

    private final Map<String, Student> rows = new HashMap<String, Student>();

    public InMemoryStudentDAO(List<Student> initial) {
        for (Student s : initial) {
            rows.put(s.getRollNo(), s);
        }
    }

    @Override
    public void insert(Student s) throws SQLException {
        if (rows.containsKey(s.getRollNo())) {
            throw new SQLException("unique constraint violated", "23000", 1);
        }
        rows.put(s.getRollNo(), s);
    }

    @Override
    public boolean update(Student s) {
        if (!rows.containsKey(s.getRollNo())) return false;
        rows.put(s.getRollNo(), s);
        return true;
    }

    @Override
    public boolean delete(String rollNo) {
        return rows.remove(rollNo) != null;
    }

    @Override
    public Student findById(String rollNo) {
        return rows.get(rollNo);
    }

    @Override
    public List<Student> findAll() {
        List<String> ids = new ArrayList<String>(rows.keySet());
        Collections.sort(ids);                       // like ORDER BY roll_no
        List<Student> out = new ArrayList<Student>(ids.size());
        for (String id : ids) out.add(rows.get(id));
        return out;
    }
}
