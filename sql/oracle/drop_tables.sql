-- Removes everything created by schema.sql so you can start again.
-- (Errors like "table or view does not exist" on a fresh database are harmless.)

DROP VIEW v_student_performance;
DROP TABLE enrollments;
DROP TABLE courses;
DROP TABLE students;
DROP SEQUENCE enroll_seq;
