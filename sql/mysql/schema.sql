-- =====================================================================
-- Student Record Management System - MySQL schema
--
-- Run in MySQL Shell (switch to SQL mode first with  \sql ):
--     \source C:/path/to/StudentRecordSystem/sql/mysql/schema.sql
-- Use forward slashes in the path, even on Windows.
-- Needs MySQL 5.7 or newer. CHECK constraints are enforced from 8.0.16;
-- older versions accept them but ignore them (the Java code validates anyway).
-- =====================================================================

CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

-- Note: MySQL (InnoDB) automatically builds a B-tree index on every PRIMARY KEY,
-- so the database has its own index; the AVL tree in the Java program is an
-- in-memory index on top of it.

CREATE TABLE students (
    roll_no     VARCHAR(20)   NOT NULL PRIMARY KEY,
    name        VARCHAR(100)  NOT NULL,
    email       VARCHAR(100),
    branch      VARCHAR(30)   NOT NULL,
    cgpa        DECIMAL(4,2)  NOT NULL,
    created_at  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_cgpa CHECK (cgpa BETWEEN 0 AND 10)
) ENGINE=InnoDB;

CREATE TABLE courses (
    course_id   VARCHAR(10)   NOT NULL PRIMARY KEY,
    course_name VARCHAR(100)  NOT NULL,
    credits     TINYINT       NOT NULL,
    CONSTRAINT chk_credits CHECK (credits BETWEEN 1 AND 6)
) ENGINE=InnoDB;

CREATE TABLE enrollments (
    enroll_id   INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    roll_no     VARCHAR(20)   NOT NULL,
    course_id   VARCHAR(10)   NOT NULL,
    marks       DECIMAL(5,2),
    CONSTRAINT uq_enrollment UNIQUE (roll_no, course_id),
    CONSTRAINT fk_enroll_student FOREIGN KEY (roll_no)   REFERENCES students(roll_no) ON DELETE CASCADE,
    CONSTRAINT fk_enroll_course  FOREIGN KEY (course_id) REFERENCES courses(course_id),
    CONSTRAINT chk_marks CHECK (marks BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE INDEX idx_enroll_course ON enrollments(course_id);

-- Per-student performance summary (used by SQL report 7)
CREATE OR REPLACE VIEW v_student_performance AS
SELECT s.roll_no,
       s.name,
       s.branch,
       s.cgpa,
       COUNT(e.enroll_id)     AS courses_taken,
       ROUND(AVG(e.marks), 2) AS avg_marks
FROM   students s
       LEFT JOIN enrollments e ON e.roll_no = s.roll_no
GROUP  BY s.roll_no, s.name, s.branch, s.cgpa;
