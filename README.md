# Student Record Management System
**AVL tree (ADSA) + Java + SQL (MySQL or Oracle) in one project**

A console application that stores student records in a SQL database and keeps two **AVL trees**
in memory as indexes, so searches stay O(log n) even when the data arrives in the worst possible
order (for example consecutive roll numbers). It works with **MySQL** and **Oracle**; the type is
detected from the `db.url` line, so switching is a one-line change.

## How the three subjects fit together

| Subject | Where it shows up |
|---------|-------------------|
| **ADSA** | `ds/AVLTree.java`: a generic AVL tree written from scratch (LL, RR, LR, RL rotations, delete with rebalancing, range queries, top-N, self-check). Two instances act as indexes: one keyed by roll number, one keyed by (CGPA, roll number). |
| **Java** | Whole application: immutable model classes, generics, DAO pattern with interfaces, service layer, custom checked exception, JDBC with `PreparedStatement`, a `Dialect` enum for the few MySQL/Oracle differences, menu-driven console UI. |
| **SQL** | `sql/mysql/schema.sql` and `sql/oracle/schema.sql`: 3 tables with primary/foreign keys, `CHECK` and `UNIQUE` constraints, auto-numbering, index, view. `db/ReportDAO.java`: joins, `GROUP BY` / `HAVING`, subquery, view, top-N. |

## Architecture

```
          Main (menu UI)
               |
        StudentService  ------------------------- validation, keeps both in sync
         /            \
 AVL indexes        StudentDAO (interface)
 (in memory)         /                 \
 idIndex            JdbcStudentDAO      InMemoryStudentDAO
 cgpaIndex          (MySQL or Oracle)   (offline demo)
```

* **Startup:** all rows are read from the database and inserted into both AVL trees.
* **Reads** (search, range, top-N, sorted listing) are answered from the trees, with no database trip.
* **Writes** go to the database first; only if it accepts them are the trees updated.
  The trees can therefore never contain something the database refused.

| Operation | AVL index | Plain list |
|-----------|-----------|------------|
| Search by roll number | O(log n) | O(n) |
| Insert / delete | O(log n) | O(n) (duplicate check) |
| Sorted listing | O(n) in-order traversal | O(n log n) sort |
| Range query (CGPA or roll no.) | O(log n + m) | O(n) |
| Top N by CGPA | O(log n + N) | O(n log n) |

Why a second tree with a composite key? Many students share a CGPA, and a tree needs unique
keys. The key `(cgpa, rollNo)` is unique, sorts by CGPA first, and makes range queries easy.

## Setup with MySQL (MySQL Shell)

### 1. Create the database and tables
Open **MySQL Shell**, connect, and switch to SQL mode:
```
\connect root@localhost:3306
\sql
\source C:/path/to/StudentRecordSystem/sql/mysql/schema.sql
\source C:/path/to/StudentRecordSystem/sql/mysql/sample_data.sql
```
Use forward slashes in the path, even on Windows. Then check:
```
USE studentdb;
SELECT COUNT(*) FROM students;      -- should print 12
```
To start over: `\source .../sql/mysql/drop_tables.sql`.

### 2. Get the MySQL JDBC driver
Download **Connector/J** (choose "Platform Independent", unzip it) from
https://dev.mysql.com/downloads/connector/j/ and copy `mysql-connector-j-x.y.z.jar` into the `lib` folder.

### 3. Tell the program how to connect
Copy `db.properties.example` to `db.properties` and put in your MySQL password:
```
db.url=jdbc:mysql://localhost:3306/studentdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=your_mysql_password
```

### 4. Build and run
| | Windows | Linux / macOS |
|---|---|---|
| Compile | `build.bat` | `./build.sh` |
| Run with the database | `run.bat` | `./run.sh` |
| Run without a database | `run.bat --offline` | `./run.sh --offline` |
| Run the website | `run-web.bat` | `./run-web.sh` |

## Setup with Oracle (for the college lab)

1. In SQL*Plus or SQL Developer run `@sql/oracle/schema.sql` and `@sql/oracle/sample_data.sql`
   (start over with `@sql/oracle/drop_tables.sql`).
2. Put `ojdbc8.jar` (`ojdbc6.jar` for 11g) in `lib`. It is in `<ORACLE_HOME>/jdbc/lib/`, or on Maven Central
   as `com.oracle.database.jdbc:ojdbc8`.
3. In `db.properties` use the Oracle lines:
   `db.url=jdbc:oracle:thin:@localhost:1521:XE` (or `jdbc:oracle:thin:@//localhost:1521/XEPDB1` for a service name),
   plus your username and password.
4. Build and run exactly as above. Nothing else changes.

### What differs between the two databases (good viva material)

| | MySQL | Oracle |
|---|---|---|
| Text / number types | `VARCHAR`, `DECIMAL(4,2)`, `INT` | `VARCHAR2`, `NUMBER(4,2)`, `NUMBER` |
| Auto ids for enrollments | `AUTO_INCREMENT` | sequence `enroll_seq.NEXTVAL` |
| Top N rows | `LIMIT ?` | `WHERE ROWNUM <= ?` |
| Sort NULL marks last | `CASE WHEN marks IS NULL ...` (used on both) | same query |
| Error codes | 1062 duplicate, 1452 FK, 3819 CHECK | ORA-00001, ORA-02291, ORA-02290 |

Offline mode uses an in-memory store with the same 12 sample students, so you can try everything
about the AVL part (search, range queries, rotations, benchmark) with no database. SQL reports and
enrollments need MySQL or Oracle.

## Website interface (the nice-looking way to run it)

```
run-web.bat            (Windows)        ./run-web.sh            (Linux / macOS)
run-web.bat --offline                   ./run-web.sh --offline
```
Your browser opens at **http://localhost:8080**. Keep the black window open while you use the site and
press `Ctrl+C` in it to stop. If port 8080 is busy, add `--port=9000`.

| Tab | What it shows |
|-----|---------------|
| **Tree** | The AVL tree drawn live. Add or delete a student and watch the nodes move as the tree rebalances. Switch between the roll-number index and the CGPA index, trace a search step by step (or click any node), see height, rotation counts and the self-check. |
| **Students** | Table with filter, add / edit / delete, and queries answered by the trees: roll-number lookup (with comparison count), CGPA range, top N, roll-number range. |
| **Reports** | The seven SQL reports with the real query shown under each result. |
| **Benchmark** | Charts and a table: AVL vs plain tree vs list, and AVL index vs a SQL query. |
| **Courses** | Add courses, enroll students, record marks. |

It is the same program underneath (same trees, same DAO classes), served by a small web server built into Java, so
nothing extra needs installing. It listens on your own computer only (127.0.0.1), so nobody else on the network can open it.
The page uses the Bricolage Grotesque font from Google Fonts when you are online and falls back to your system font when you are not.

## Menu (console version)

| # | Feature |
|---|---------|
| 1-4 | Add, search, update, delete a student. Search shows how many comparisons it took. |
| 5 | Display all students in sorted order (in-order traversal). |
| 6-8 | Range search by CGPA, range search by roll number, top N by CGPA. |
| 9 | Tree info: height versus the theoretical limits, rotation counts (LL/RR/LR/RL), self-check, and a sideways picture of the tree with balance factors. |
| 10 | Seven SQL reports. The query is printed above each result. |
| 11 | Courses and enrollments (add course, enroll, record marks). |
| 12 | **Benchmark:** AVL vs unbalanced BST vs list on sorted input, then AVL vs one SQL query per lookup. |
| 13 | Rebuild both indexes from the database. |

## The benchmark (the "why")

Sorted roll numbers are the worst case for an ordinary binary search tree: it turns into a linked list.
The benchmark inserts 1,000 to 20,000 sorted roll numbers into an AVL tree and into a plain BST.
The BST height equals N, while the AVL height stays around log2(N) (15 for 20,000 records), and the search times
follow the same pattern. Exact timings depend on your computer.

## Tests

```
java -cp out AVLTreeTest
```
Checks the four rotation cases, balance after 100,000 sorted inserts, delete cases, 30,000 random insert/delete
operations compared against Java's `TreeMap`, range queries, top-N and the CGPA composite key.
It should end with `ALL ... CHECKS PASSED`.

## Troubleshooting

| Message | Meaning |
|---------|---------|
| `MySQL JDBC driver not found` / `Oracle JDBC driver not found` | The jar is missing from `lib`. |
| `Database settings missing` | Create `db.properties` (step 3). |
| `Wrong database username or password` | Check `db.user` and `db.password`. |
| `Database 'studentdb' not found` (MySQL 1049) | Run `sql/mysql/schema.sql`; it creates the database. |
| `Table or view not found` | Run the schema script for your database, as the same user you connect with. |
| `Cannot reach the database server` / Oracle listener errors | Database not running, or wrong host, port or name in `db.url`. MySQL default port is 3306. |
| `Port 8080 is already in use` | Another program uses it. Run `run-web.bat --port=9000`. |
| `Public Key Retrieval is not allowed` | Keep `allowPublicKeyRetrieval=true` in the MySQL `db.url`. |

## Folder layout

```
src/app/Main.java                 console menu, and the --web switch
src/app/WebServer.java            the website's server and JSON API
web/index.html                    the website itself (one file, no libraries)
src/ds/AVLTree.java               the AVL tree
src/model/                        Student, CgpaKey (composite index key)
src/service/                      StudentService, StudentException
src/db/                           DBConnection, Dialect, StudentDAO, JdbcStudentDAO, InMemoryStudentDAO,
                                  ReportDAO, EnrollmentDAO, DbErrors, SampleData
src/util/                         Benchmark, UnbalancedBST, ReportTable, Json, Text
test/AVLTreeTest.java             unit tests
sql/mysql/                        schema.sql, sample_data.sql, drop_tables.sql
sql/oracle/                       schema.sql, sample_data.sql, drop_tables.sql
lib/                              put the JDBC driver jar here
```
