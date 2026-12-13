
# Student Record Management System

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Oracle](https://img.shields.io/badge/Oracle-F80000?style=for-the-badge&logo=oracle&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)

## Overview

A full-stack Student Record Management System that integrates Advanced Data Structures and Algorithms (ADSA), Object-Oriented Programming (OOP), and Database Management Systems (DBMS).

The system uses custom-built AVL trees for efficient in-memory indexing and JDBC for persistent database storage. It provides an interactive web interface and a menu-driven console application for managing student records, visualizing tree operations, generating SQL reports, and benchmarking algorithm performance.



## Application Screenshots

### 1. Interactive AVL Tree — Roll Number Indexing

Visual representation of the self-balancing AVL tree indexed by student roll numbers, displaying node balance factors and tree structure.

![Roll Number Index](screenshot/Screenshot%202026-12-14%20011426.png)

### 2. CGPA-Based AVL Tree Indexing

A secondary AVL tree indexed by CGPA, enabling efficient academic ranking and range-based queries.

![CGPA Index](screenshot/Screenshot%202026-12-14%20011523.png)

### 3. Interactive Search Path Visualization

Highlights the traversal path during a student search and displays the number of comparisons required to locate a record.

![Search Visualization](screenshot/Screenshot%202026-12-14%20011555.png)

### 4. Top-N Student Ranking

Retrieves the highest-performing students using the CGPA-based AVL tree index.

![Student Ranking](screenshot/Screenshot%202026-12-14%20011721.png)

### 5. Student Management Interface

An interactive form for adding student records, including roll number, name, branch, CGPA and email.

![Add Student](screenshot/Screenshot%202026-12-14%20011731.png)

### 6. Course and Marks Management

An interface for creating courses, enrolling students and recording academic marks. Database connectivity is required for this module.

![Course Management](screenshot/Screenshot%202026-12-14%20011750.png)

> The screenshots above were captured in offline demonstration mode.

  
## Project Screenshots

### Main Dashboard
![Dashboard](screenshots/dashboard.png)

### Interactive AVL Tree Visualization
![AVL Tree](screenshots/avl-tree.png)

### Student Management
![Student Management](screenshots/students.png)

### Performance Benchmarking
![Benchmark](screenshots/benchmark.png)


## Technology Stack

| Category | Technology |
|---|---|
| Backend | Java |
| Frontend | HTML, CSS, JavaScript |
| Database | MySQL, Oracle |
| Database Connectivity | JDBC |
| Data Structures | AVL Tree, Binary Search Tree |
| Architecture | DAO Pattern, Service Layer |
| Web Server | Java HTTP Server |
| Development Environment | Visual Studio Code |

## System Architecture

```mermaid
flowchart TD
    A[User] --> B[Web Interface]
    A --> C[Console Interface]
    B --> D[Java Web Server]
    D --> E[Student Service]
    C --> E
    E --> F[AVL Tree Indexes]
    E --> G[Student DAO]
    F --> H[Roll Number Index]
    F --> I[CGPA Index]
    G --> J[JDBC DAO]
    G --> K[In-Memory DAO]
    J --> L[MySQL or Oracle]
    K --> M[Offline Demo]
```

The application loads student records into two AVL tree indexes during startup.

Searches and ranking operations are handled through the in-memory indexes. Database writes are performed before updating the AVL trees to maintain consistency.

## Application Modules

### 1. Interactive AVL Tree

- Real-time tree visualization.
- Search path tracing.
- Automatic tree rebalancing.
- Tree height and balance factor analysis.
- Rotation statistics.
- Roll number and CGPA indexes.

### 2. Student Management

- Add, update and delete student records.
- Search students by roll number.
- Filter students by CGPA.
- Display sorted student records.
- Generate Top-N student rankings.

### 3. Database Reports

- SQL joins and subqueries.
- Aggregate functions.
- GROUP BY and HAVING clauses.
- Database views.
- Seven SQL-based reports.

### 4. Performance Benchmarking

Compares the performance of:

- AVL Tree
- Unbalanced Binary Search Tree
- Linear List
- AVL index versus SQL lookup

### 5. Course Management

- Add courses.
- Enroll students.
- Record student marks.
- Manage enrollment records.

## Algorithm and Time Complexity

The project implements a self-balancing AVL tree to maintain efficient searching, insertion and deletion.

| Operation | AVL Tree | Linear List |
|---|---|---|
| Search | O(log n) | O(n) |
| Insertion with duplicate check | O(log n) | O(n) |
| Deletion | O(log n) | O(n) |
| Sorted Listing | O(n) | O(n log n) |
| Range Query | O(log n + k) | O(n) |
| Top-N Query | O(log n + N) | O(n log n) |

Here, k represents the number of records returned by a range query.

These complexities describe the in-memory data structures, excluding database and network overhead.

### Dual Indexing

The system maintains two separate AVL trees:

- Roll Number Index: Efficient student lookup.
- CGPA Index: Efficient ranking and range queries.

The CGPA index uses a composite key consisting of CGPA and roll number to handle students with identical CGPAs.

## Object-Oriented Programming Concepts

- Encapsulation
- Abstraction
- Interfaces
- Polymorphism
- Generics
- Exception Handling
- DAO Design Pattern
- Separation of Concerns

## Database Design

The relational database consists of three primary tables:

- Students
- Courses
- Enrollments

```mermaid
erDiagram
    STUDENTS ||--o{ ENROLLMENTS : has
    COURSES ||--o{ ENROLLMENTS : contains
```

Database concepts implemented:

- Primary Keys
- Foreign Keys
- Unique Constraints
- Check Constraints
- SQL Views
- Indexing
- Prepared Statements
- Joins and Subqueries

## Project Structure

```text
StudentRecordSystem/
│
├── src/
│   ├── app/
│   │   ├── Main.java
│   │   └── WebServer.java
│   ├── ds/
│   │   └── AVLTree.java
│   ├── model/
│   ├── service/
│   ├── db/
│   └── util/
│
├── sql/
│   ├── mysql/
│   └── oracle/
│
├── web/
│   └── index.html
│
├── test/
│   └── AVLTreeTest.java
│
├── lib/
├── build.bat
├── build.sh
├── run.bat
├── run.sh
├── run-web.bat
├── run-web.sh
├── db.properties.example
├── .gitignore
└── README.md
```

## Installation and Setup

### Prerequisites

- Java Development Kit (JDK 8 or newer)
- Git
- MySQL or Oracle Database (optional for offline mode)
- JDBC Driver (required for database mode)

### 1. Clone the Repository

```bash
git clone https://github.com/anshvermx/Student-Record-Management-System.git
cd Student-Record-Management-System
```

### 2. Build the Project

Windows:

```powershell
.\build.bat
```

Linux/macOS:

```bash
chmod +x *.sh
./build.sh
```

### 3. Run the Web Application

To run without configuring a database:

Windows:

```powershell
.\run-web.bat --offline
```

Linux/macOS:

```bash
./run-web.sh --offline
```

Open the following URL in your browser:

http://localhost:8080

Offline mode includes 12 sample student records and supports AVL tree operations and benchmarking.

SQL reports and enrollment features require a configured database.

### 4. Run the Console Application

Windows:

```powershell
.\run.bat --offline
```

Linux/macOS:

```bash
./run.sh --offline
```

## Database Configuration

### MySQL

1. Install MySQL.
2. Execute `sql/mysql/schema.sql`.
3. Execute `sql/mysql/sample_data.sql`.
4. Download the MySQL Connector/J JDBC driver.
5. Place the JDBC JAR file inside the `lib` directory.
6. Copy `db.properties.example` to `db.properties`.

Configure the following properties:

```properties
db.url=jdbc:mysql://localhost:3306/studentdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=your_username
db.password=your_password
```

Download JDBC Driver:

https://dev.mysql.com/downloads/connector/j/

### Oracle

1. Execute `sql/oracle/schema.sql`.
2. Execute `sql/oracle/sample_data.sql`.
3. Place a compatible Oracle JDBC driver in `lib`.
4. Configure `db.properties`.

```properties
db.url=jdbc:oracle:thin:@localhost:1521:XE
db.user=your_username
db.password=your_password
```

The connection URL determines which database dialect is used.

### Start the Application

Windows:

```powershell
.\run-web.bat
```

Linux/macOS:

```bash
./run-web.sh
```

Never commit your actual database credentials to GitHub.

## Testing

The project includes automated AVL tree tests covering:

- All four AVL rotation cases.
- 100,000 sorted insertions.
- Node deletion and rebalancing.
- 30,000 randomized insert/delete operations.
- Comparison against Java TreeMap.
- Range queries.
- Top-N queries.
- Composite CGPA keys.

After building the project, run:

```bash
java -cp out AVLTreeTest
```

## Performance Analysis

The benchmarking module evaluates the behavior of AVL trees and ordinary binary search trees on sorted input ranging from 1,000 to 20,000 records.

An ordinary BST can become skewed when inserting sorted data, whereas an AVL tree maintains logarithmic height through automatic rotations.

Actual execution times depend on the hardware and database configuration.

## Troubleshooting

| Problem | Solution |
|---|---|
| JDBC driver not found | Place the correct JAR file in `lib` |
| Database settings missing | Create `db.properties` |
| Database connection failed | Verify credentials, URL and database service |
| Table not found | Execute the appropriate schema script |
| Port 8080 already in use | Run with `--port=9000` |
| Compilation failed | Check the JDK installation |

## Future Enhancements

- Role-based authentication.
- Student and administrator dashboards.
- REST API integration.
- Cloud database deployment.
- Export reports to CSV and PDF.
- Docker-based deployment.
- Enhanced analytics dashboard.

## Contributors

Developed as a collaborative academic project integrating Java, DBMS and Advanced Data Structures and Algorithms.

## Author Profile

**Ansh Verma**

GitHub: [@anshvermx](https://github.com/anshvermx)

---

If you find this project useful, consider giving the repository a star.
