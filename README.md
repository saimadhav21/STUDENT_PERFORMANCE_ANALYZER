# Student Performance Analyzer

A Java console application for managing student records, storing marks across two exams (5 subjects), computing class and branch rankings, and generating performance reports. All data files are written using `FileWriter`, and timestamps use the Java Date and Time API (`java.time`).

## Features

- **Student Management**: Add, update (name, branch, year, section, contact), search (by ID or partial name), and delete students (cascades deletion of that student's exam results).
- **Marks Management**: Enter all 5 subject marks for Exam 1 or Exam 2, or update a single subject mark for an existing record.
- **Performance Analysis & Rankings**:
  - View all students with totals, averages, grades, pass/fail status, and creation timestamp
  - Top 5 students (competition ranking: ties share the same rank, e.g., `1, 1, 3`)
  - Students below class average
  - Highest and lowest subject averages
  - Branch-wise rankings
  - Subject toppers (handles ties)
  - Class statistics (registered, evaluated, passed/failed counts & percentages, highest, lowest, class average)
- **Comparisons & Reports**:
  - Compare Exam 1 vs Exam 2 for one student or all students with improvement/decline/unchanged trends
  - Detailed individual student report with subject-wise pass/fail status, class rank, branch rank, creation timestamp, and report generation timestamp
- **File Handling (`FileWriter`) & Timestamps (`java.time`)**:
  - Uses `FileWriter` directly (overwrite mode for full saves, append mode for adding records and logs)
  - Stores an immutable `createdAt` timestamp (`yyyy-MM-dd HH:mm:ss`) when each student is created and preserves it across updates
  - Logs create, update, and delete actions to `data/activity_log.txt`

## Requirements

- Java JDK 8 or higher (required for `java.time.LocalDateTime` and `java.time.format.DateTimeFormatter`)
- Verified with OpenJDK `25.0.5.1`

## Getting Started

1. Clone or open the project directory:

   ```bash
   git clone https://github.com/saimadhav21/STUDENT_PERFORMANCE_ANALYZER.git
   cd STUDENT_PERFORMANCE_ANALYZER
   ```

2. Compile all Java source files:

   ```bash
   javac *.java
   ```

3. Run the application:

   ```bash
   java Main
   ```

On first run (if `data/` or any data file is missing/empty), `FileManager` creates the `data/` directory and initializes default pipe-delimited text files automatically.

## Menu Options

| Option | Description |
| --- | --- |
| `1` | Add Student |
| `2` | Enter/Update Marks (Exam `1` or `2`) |
| `3` | Update Student |
| `4` | Delete Student |
| `5` | All Students |
| `6` | Top 5 |
| `7` | Below Average |
| `8` | High/Low Subjects |
| `9` | Branch Rankings |
| `10` | Search (ID or Name) |
| `11` | Subject Toppers |
| `12` | Class Stats |
| `13` | Compare Exams (one student or all students) |
| `14` | Student Report |
| `0` | Exit |

## Project Structure

```text
STUDENT_PERFORMANCE_ANALYZER/
├── Main.java              # Console entry point, menu loop, input validation, activity logging
├── Student.java           # Student model with immutable createdAt timestamp
├── StudentManager.java    # In-memory student CRUD and search operations
├── ExamResult.java        # Exam result model (5 subjects, total, average)
├── MarksManager.java      # Marks lookup, save, single-subject update, cascade delete
├── AnalysisManager.java   # Pass/fail, grading, sorting, ranking, stats, trends
├── ReportManager.java     # Formatted console reports with timestamps
├── FileManager.java       # FileReader/BufferedReader reads, FileWriter writes, java.time helper
├── .gitignore             # Ignores compiled *.class files
└── data/
    ├── students.txt       # Student records and creation timestamps
    ├── results.txt        # Exam 1 and Exam 2 marks
    ├── subjects.txt       # Configurable list of 5 subject names
    ├── grade_rules.txt    # Configurable per-subject pass mark and grade cutoffs
    └── activity_log.txt   # Timestamped audit log of changes
```

## Data File Formats

All files under `data/` use pipe (`|`) as the field delimiter:

| File | Header | Notes |
| --- | --- | --- |
| `data/students.txt` | `studentId\|name\|branch\|year\|section\|contact\|createdAt` | Also supports loading legacy 6-column rows (missing `createdAt` defaults to `N/A`). Appending checks the trailing newline via `RandomAccessFile`. |
| `data/results.txt` | `studentId\|examNo\|m0\|m1\|m2\|m3\|m4` | `examNo` is `1` or `2`; each mark is in `0`–`100`. |
| `data/subjects.txt` | `code\|name` | Configurable 5 subjects. Current data uses `BEFA`, `BDA`, `CCS`, `EML`, `ES`. Defaults to `Mathematics`, `Physics`, `Computer Science`, `English`, `Electronics` if recreated. |
| `data/grade_rules.txt` | `grade\|minAverage\|remark` | Defines `PASS_MARK` and passing grade cutoffs. |
| `data/activity_log.txt` | `timestamp\|action\|details` | Records `ADD_STUDENT`, `UPDATE_STUDENT`, `DELETE_STUDENT`, `ADD_MARKS`, `UPDATE_MARKS`, and `UPDATE_MARK`. |

## Grading Rules

Configured in `data/grade_rules.txt`. A student must score at least `40.0` (`PASS_MARK`) in **every** subject to pass; failing any single subject assigns grade `F`.

| Grade | Minimum Average | Remark |
| --- | --- | --- |
| `A+` | `90.0` | PASS |
| `A` | `80.0` | PASS |
| `B+` | `70.0` | PASS |
| `B` | `60.0` | PASS |
| `C` | `50.0` | PASS |
| `D` | `40.0` | PASS |
| `F` | `0.0` | FAIL |

## Input Rules

- Text fields are required and cannot contain `|`.
- **Year**: whole number from `1` to `4`.
- **Exam**: `1` or `2`.
- **Marks**: number from `0` to `100`.
- **Contact**: exactly `10` digits.
- **Branch** and **Section** are stored in uppercase.

## File Handling & Date/Time Details

- **File writing (`FileManager.java`)**: Uses `java.io.FileWriter` directly in `initFile`, `appendStudent`, `saveStudents`, `appendResult`, `saveResults`, and `logActivity`, with `System.lineSeparator()` for line endings and `new FileWriter(file, true)` for appends.
- **Date & Time (`FileManager.getCurrentDateTime()`)**: Uses `java.time.LocalDateTime.now()` formatted with `java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")`:
  - Saved in `students.txt` as `createdAt` when a student is created
  - Printed on student creation (`Student saved. Created On: ...`), startup, `All Students`, `Search`, `Class Statistics`, and `Student Report`
  - Written to `data/activity_log.txt` for every data modification
