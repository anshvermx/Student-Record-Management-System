package model;

/**
 * One student record. Immutable on purpose: an "update" creates a new Student
 * object, so an object stored inside an AVL tree can never change underneath
 * the tree (which would silently break the CGPA index ordering).
 */
public final class Student {

    private final String rollNo;
    private final String name;
    private final String email;   // may be null
    private final String branch;
    private final double cgpa;

    public Student(String rollNo, String name, String email, String branch, double cgpa) {
        this.rollNo = rollNo;
        this.name = name;
        this.email = email;
        this.branch = branch;
        this.cgpa = cgpa;
    }

    public String getRollNo() { return rollNo; }
    public String getName()   { return name; }
    public String getEmail()  { return email; }
    public String getBranch() { return branch; }
    public double getCgpa()   { return cgpa; }

    @Override
    public String toString() {
        return rollNo + " | " + name + " | " + branch + " | " + String.format("%.2f", cgpa)
                + (email == null ? "" : " | " + email);
    }
}
