-- Removes everything created by schema.sql so you can start again.
--     \source C:/path/to/StudentRecordSystem/sql/mysql/drop_tables.sql

USE studentdb;

DROP VIEW  IF EXISTS v_student_performance;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;
