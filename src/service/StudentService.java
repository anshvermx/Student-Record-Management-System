package service;

import db.DbErrors;
import db.StudentDAO;
import ds.AVLTree;
import model.CgpaKey;
import model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Business logic that ties the three subjects together.
 *
 *   - Two AVL trees are the in-memory indexes (ADSA):
 *       idIndex   : roll number        -> Student   (point lookups, sorted listing)
 *       cgpaIndex : (cgpa, roll number) -> Student   (range queries, top-N)
 *   - The DAO is the persistent store (SQL database - Oracle or MySQL - via JDBC).
 *
 * Write rule: the DATABASE is written first. Only if that succeeds are the
 * trees changed, so the trees can never claim something the database refused.
 * Read rule: lookups are answered from the trees, with no database round trip.
 */
public class StudentService {

    private final StudentDAO dao;
    private final AVLTree<String, Student> idIndex = new AVLTree<String, Student>();
    private final AVLTree<CgpaKey, Student> cgpaIndex = new AVLTree<CgpaKey, Student>();

    public StudentService(StudentDAO dao) {
        this.dao = dao;
    }

    // ------------------------------------------------------------------
    // Startup
    // ------------------------------------------------------------------

    /** (Re)builds both indexes from the database. @return number of students loaded. */
    public int loadFromDatabase() throws StudentException {
        try {
            List<Student> all = dao.findAll();
            idIndex.clear();
            cgpaIndex.clear();
            for (Student s : all) {
                indexInsert(s);
            }
            return all.size();
        } catch (SQLException e) {
            throw new StudentException("Could not load students: " + DbErrors.friendly(e), e);
        }
    }

    // ------------------------------------------------------------------
    // Create / update / delete
    // ------------------------------------------------------------------

    /** Validates, saves to the database, then indexes. @return the cleaned record that was stored. */
    public Student addStudent(Student raw) throws StudentException {
        Student s = clean(raw);
        if (idIndex.containsKey(s.getRollNo())) {            // O(log n), no database trip
            throw new StudentException("Roll number " + s.getRollNo() + " already exists.");
        }
        try {
            dao.insert(s);
        } catch (SQLException e) {
            throw new StudentException(DbErrors.friendly(e), e);
        }
        indexInsert(s);
        return s;
    }

    /** Replaces the stored record with the same roll number. @return the cleaned record. */
    public Student updateStudent(Student raw) throws StudentException {
        Student s = clean(raw);
        Student old = idIndex.search(s.getRollNo());
        if (old == null) {
            throw new StudentException("Roll number " + s.getRollNo() + " does not exist.");
        }
        try {
            dao.update(s);
        } catch (SQLException e) {
            throw new StudentException(DbErrors.friendly(e), e);
        }
        idIndex.update(s.getRollNo(), s);
        // The CGPA key may have changed, so remove the old entry and add the new one.
        cgpaIndex.delete(new CgpaKey(old.getCgpa(), old.getRollNo()));
        cgpaIndex.insert(new CgpaKey(s.getCgpa(), s.getRollNo()), s);
        return s;
    }

    public void deleteStudent(String rollNo) throws StudentException {
        String roll = normalizeRoll(rollNo);
        Student old = idIndex.search(roll);
        if (old == null) {
            throw new StudentException("Roll number " + roll + " does not exist.");
        }
        try {
            dao.delete(roll);
        } catch (SQLException e) {
            throw new StudentException(DbErrors.friendly(e), e);
        }
        idIndex.delete(roll);
        cgpaIndex.delete(new CgpaKey(old.getCgpa(), roll));
    }

    // ------------------------------------------------------------------
    // Queries (all answered from the AVL trees)
    // ------------------------------------------------------------------

    /** O(log n) lookup by roll number. @return the student or null. */
    public Student findByRoll(String rollNo) {
        return idIndex.search(normalizeRoll(rollNo));
    }

    public boolean exists(String rollNo) {
        return idIndex.containsKey(normalizeRoll(rollNo));
    }

    /** Everyone, sorted by roll number (in-order traversal of the ID tree). */
    public List<Student> allSorted() {
        return idIndex.inOrder();
    }

    public List<Student> rangeByRoll(String from, String to) {
        String lo = normalizeRoll(from);
        String hi = normalizeRoll(to);
        return idIndex.range(lo, hi);
    }

    public List<Student> rangeByCgpa(double lo, double hi) throws StudentException {
        if (Double.isNaN(lo) || Double.isNaN(hi) || lo < 0 || hi > 10 || lo > hi) {
            throw new StudentException("CGPA range must satisfy 0 <= low <= high <= 10.");
        }
        return cgpaIndex.range(CgpaKey.lowerBound(round2(lo)), CgpaKey.upperBound(round2(hi)));
    }

    /** The n best students by CGPA, best first. */
    public List<Student> topByCgpa(int n) {
        return cgpaIndex.largest(Math.max(n, 0));
    }

    public AVLTree<String, Student> getIdIndex() {
        return idIndex;
    }

    public AVLTree<CgpaKey, Student> getCgpaIndex() {
        return cgpaIndex;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private void indexInsert(Student s) {
        idIndex.insert(s.getRollNo(), s);
        cgpaIndex.insert(new CgpaKey(s.getCgpa(), s.getRollNo()), s);
    }

    /** Roll numbers are case-insensitive for the user: trim and upper-case. */
    public static String normalizeRoll(String rollNo) {
        return rollNo == null ? "" : rollNo.trim().toUpperCase();
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;     // matches the NUMBER(4,2) / DECIMAL(4,2) column
    }

    /** Validates and normalizes a record. Throws StudentException with a clear reason. */
    private Student clean(Student s) throws StudentException {
        String roll = normalizeRoll(s.getRollNo());
        if (!roll.matches("[A-Z0-9]{3,20}")) {
            throw new StudentException("Roll number must be 3-20 letters/digits (example: 25BCS10105).");
        }
        String name = s.getName() == null ? "" : s.getName().trim();
        if (name.isEmpty() || name.length() > 100) {
            throw new StudentException("Name is required (max 100 characters).");
        }
        String branch = s.getBranch() == null ? "" : s.getBranch().trim().toUpperCase();
        if (branch.isEmpty() || branch.length() > 30) {
            throw new StudentException("Branch is required (max 30 characters).");
        }
        String email = s.getEmail() == null ? "" : s.getEmail().trim();
        if (email.isEmpty()) {
            email = null;
        } else if (email.length() > 100 || email.indexOf('@') < 1 || email.indexOf(' ') >= 0) {
            throw new StudentException("Email looks invalid (leave it blank if you have none).");
        }
        double cgpa = s.getCgpa();
        if (Double.isNaN(cgpa) || cgpa < 0 || cgpa > 10) {
            throw new StudentException("CGPA must be between 0 and 10.");
        }
        return new Student(roll, name, email, branch, round2(cgpa));
    }
}
