package model;

/**
 * Composite key for the secondary (CGPA) AVL index.
 *
 * Many students can share the same CGPA, but an AVL tree needs unique keys.
 * So the key is (cgpa, rollNo): ordered by CGPA first, roll number second.
 * This also makes range queries easy: every student with CGPA in [lo, hi]
 * lies between lowerBound(lo) and upperBound(hi).
 */
public final class CgpaKey implements Comparable<CgpaKey> {

    private final double cgpa;
    private final String rollNo;

    public CgpaKey(double cgpa, String rollNo) {
        this.cgpa = cgpa;
        this.rollNo = rollNo;
    }

    /** Smallest possible key with this CGPA (empty roll number sorts first). */
    public static CgpaKey lowerBound(double cgpa) {
        return new CgpaKey(cgpa, "");
    }

    /** Largest possible key with this CGPA (highest char sorts last). */
    public static CgpaKey upperBound(double cgpa) {
        return new CgpaKey(cgpa, "￿");
    }

    public double getCgpa()  { return cgpa; }
    public String getRollNo() { return rollNo; }

    @Override
    public int compareTo(CgpaKey other) {
        int c = Double.compare(cgpa, other.cgpa);
        return c != 0 ? c : rollNo.compareTo(other.rollNo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CgpaKey)) return false;
        return compareTo((CgpaKey) o) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * Double.hashCode(cgpa) + rollNo.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%.2f|%s", cgpa, rollNo);
    }
}
