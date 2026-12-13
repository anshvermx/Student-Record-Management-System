-- Sample data (run after schema.sql):   @sql/sample_data.sql
-- All names and e-mail addresses are made up.

INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10105', 'Aarav Sharma',   'aarav.sharma@example.com',   'CSE', 8.72);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10112', 'Diya Verma',     'diya.verma@example.com',     'CSE', 9.14);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10120', 'Rohan Mehta',    'rohan.mehta@example.com',    'IT',  7.85);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10134', 'Ananya Singh',   'ananya.singh@example.com',   'CSE', 8.31);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10147', 'Kabir Malhotra', 'kabir.malhotra@example.com', 'ECE', 7.42);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10151', 'Ishita Gupta',   'ishita.gupta@example.com',   'IT',  9.38);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10166', 'Vivaan Kapoor',  'vivaan.kapoor@example.com',  'CSE', 6.95);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10173', 'Meera Nair',     'meera.nair@example.com',     'ECE', 8.05);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10188', 'Arjun Reddy',    'arjun.reddy@example.com',    'IT',  8.89);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10192', 'Saanvi Joshi',   'saanvi.joshi@example.com',   'CSE', 9.01);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10205', 'Dev Chauhan',    'dev.chauhan@example.com',    'ECE', 7.18);
INSERT INTO students (roll_no, name, email, branch, cgpa) VALUES ('25BCS10219', 'Tanya Bansal',   'tanya.bansal@example.com',   'IT',  8.47);

INSERT INTO courses (course_id, course_name, credits) VALUES ('JAVA101', 'Object Oriented Programming with Java', 4);
INSERT INTO courses (course_id, course_name, credits) VALUES ('ADSA201', 'Advanced Data Structures and Algorithms', 4);
INSERT INTO courses (course_id, course_name, credits) VALUES ('DBMS201', 'Database Management Systems', 4);
INSERT INTO courses (course_id, course_name, credits) VALUES ('MATH101', 'Discrete Mathematics', 3);
INSERT INTO courses (course_id, course_name, credits) VALUES ('CN301',   'Computer Networks', 3);
INSERT INTO courses (course_id, course_name, credits) VALUES ('OS301',   'Operating Systems', 4);

INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10105', 'JAVA101', 88);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10105', 'ADSA201', 91);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10105', 'DBMS201', 84);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10112', 'JAVA101', 94);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10112', 'ADSA201', 96);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10112', 'MATH101', 89);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10120', 'JAVA101', 72);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10120', 'DBMS201', 78);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10134', 'ADSA201', 81);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10134', 'DBMS201', 86);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10134', 'CN301',   79);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10147', 'JAVA101', 68);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10147', 'OS301',   74);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10151', 'ADSA201', 97);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10151', 'DBMS201', 93);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10151', 'JAVA101', 95);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10166', 'MATH101', 63);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10166', 'JAVA101', 70);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10173', 'CN301',   82);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10173', 'OS301',   80);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10188', 'ADSA201', 90);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10188', 'JAVA101', 87);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10188', 'DBMS201', 85);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10192', 'ADSA201', 92);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10192', 'OS301',   88);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10205', 'CN301',   71);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10205', 'MATH101', 66);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10219', 'DBMS201', 83);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10219', 'JAVA101', 80);
INSERT INTO enrollments (enroll_id, roll_no, course_id, marks) VALUES (enroll_seq.NEXTVAL, '25BCS10219', 'OS301',   NULL);

COMMIT;
