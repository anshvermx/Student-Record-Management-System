-- =====================================================================
-- Student Record Management System - Oracle schema
-- Run in SQL*Plus:        @sql/schema.sql
-- Or paste into Oracle SQL Developer and run as a script (F5).
-- Works on Oracle 11g XE and newer (no 12c-only syntax is used).
-- =====================================================================

-- Note: Oracle automatically builds a B-tree index on every PRIMARY KEY,
-- so the database has its own index; the AVL tree in the Java program is an
-- in-memory index on top of it.

CREATE TABLE students (
    roll_no     VARCHAR2(20)  PRIMARY KEY,
    name        VARCHAR2(100) NOT NULL,
    email       VARCHAR2(100),
    branch      VARCHAR2(30)  NOT NULL,
    cgpa        NUMBER(4,2)   NOT NULL CONSTRAINT chk_cgpa CHECK (cgpa BETWEEN 0 AND 10),
    created_at  DATE          DEFAULT SYSDATE
);

CREATE TABLE courses (
    course_id   VARCHAR2(10)  PRIMARY KEY,
    course_name VARCHAR2(100) NOT NULL,
    credits     NUMBER(1)     NOT NULL CONSTRAINT chk_credits CHECK (credits BETWEEN 1 AND 6)
);

CREATE TABLE enrollments (
    enroll_id   NUMBER        PRIMARY KEY,
    roll_no     VARCHAR2(20)  NOT NULL REFERENCES students(roll_no) ON DELETE CASCADE,
    course_id   VARCHAR2(10)  NOT NULL REFERENCES courses(course_id),
    marks       NUMBER(5,2)   CONSTRAINT chk_marks CHECK (marks BETWEEN 0 AND 100),
    CONSTRAINT uq_enrollment UNIQUE (roll_no, course_id)
);

CREATE SEQUENCE enroll_seq START WITH 1 INCREMENT BY 1;

CREATE INDEX idx_enroll_course ON enrollments(course_id);

-- Per-student performance summary (used by SQL report 7)
CREATE OR REPLACE VIEW v_student_performance AS
SELECT s.roll_no,
       s.name,
       s.branch,
       s.cgpa,
       COUNT(e.enroll_id)   AS courses_taken,
       ROUND(AVG(e.marks), 2) AS avg_marks
FROM   students s
       LEFT JOIN enrollments e ON e.roll_no = s.roll_no
GROUP  BY s.roll_no, s.name, s.branch, s.cgpa;
