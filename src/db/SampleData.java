package db;

import model.Student;

import java.util.ArrayList;
import java.util.List;

/** The same 12 students as sql/sample_data.sql, used by the offline demo mode. */
public final class SampleData {

    private SampleData() {}

    public static List<Student> students() {
        List<Student> list = new ArrayList<Student>();
        list.add(new Student("25BCS10105", "Aarav Sharma",   "aarav.sharma@example.com",   "CSE", 8.72));
        list.add(new Student("25BCS10112", "Diya Verma",     "diya.verma@example.com",     "CSE", 9.14));
        list.add(new Student("25BCS10120", "Rohan Mehta",    "rohan.mehta@example.com",    "IT",  7.85));
        list.add(new Student("25BCS10134", "Ananya Singh",   "ananya.singh@example.com",   "CSE", 8.31));
        list.add(new Student("25BCS10147", "Kabir Malhotra", "kabir.malhotra@example.com", "ECE", 7.42));
        list.add(new Student("25BCS10151", "Ishita Gupta",   "ishita.gupta@example.com",   "IT",  9.38));
        list.add(new Student("25BCS10166", "Vivaan Kapoor",  "vivaan.kapoor@example.com",  "CSE", 6.95));
        list.add(new Student("25BCS10173", "Meera Nair",     "meera.nair@example.com",     "ECE", 8.05));
        list.add(new Student("25BCS10188", "Arjun Reddy",    "arjun.reddy@example.com",    "IT",  8.89));
        list.add(new Student("25BCS10192", "Saanvi Joshi",   "saanvi.joshi@example.com",   "CSE", 9.01));
        list.add(new Student("25BCS10205", "Dev Chauhan",    "dev.chauhan@example.com",    "ECE", 7.18));
        list.add(new Student("25BCS10219", "Tanya Bansal",   "tanya.bansal@example.com",   "IT",  8.47));
        return list;
    }
}
