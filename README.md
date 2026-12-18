# Library Management System

A desktop **Library Management System** built with **Java**, **Java Swing**, and **MySQL** using a clean Model-DAO-GUI layered architecture. Originally created as an academic group project and subsequently audited, debugged, secured, and documented for maintainable local execution and portfolio presentation.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Problem Statement](#2-problem-statement)
3. [Objectives](#3-objectives)
4. [Key Features](#4-key-features)
5. [Technology Stack](#5-technology-stack)
6. [System Architecture](#6-system-architecture)
7. [Application Workflow](#7-application-workflow)
8. [Database Overview](#8-database-overview)
9. [Screenshots](#9-screenshots)
10. [Complete Project Folder Structure](#10-complete-project-folder-structure)
11. [Prerequisites](#11-prerequisites)
12. [Installation Instructions](#12-installation-instructions)
13. [Database Setup](#13-database-setup)
14. [Configuration Instructions](#14-configuration-instructions)
15. [How to Run the Project](#15-how-to-run-the-project)
16. [How to Test the Project](#16-how-to-test-the-project)
17. [Implemented Modules](#17-implemented-modules)
18. [Known Limitations](#18-known-limitations)
19. [Future Improvements](#19-future-improvements)
20. [Documentation Links](#20-documentation-links)
21. [Attribution and Project Ownership](#21-attribution-and-project-ownership)
22. [License Information](#22-license-information)

---

## 1. Project Overview

This application helps library staff manage book catalogs, categories, authors, publishers, registered members, and book issue/return transactions through a desktop GUI backed by a relational MySQL database.

## 2. Problem Statement

Manual or spreadsheet-based library tracking is error-prone when tracking available copies across multiple books, linking books to authors/publishers/categories, recording member loans, and calculating overdue fines on returns.

## 3. Objectives

- Provide a simple desktop interface for librarian/admin authentication and daily library operations.
- Maintain normalized master data for categories, authors, publishers, books, and members.
- Ensure atomic, transactional updates when issuing and returning books so `available_copies` remains consistent with active loans.
- Calculate overdue days and late fines automatically during book returns.

## 4. Key Features

- **Staff Authentication:** Login screen (`LoginForm`) backed by `Users` table with PBKDF2-HMAC-SHA256 password verification and transparent legacy plaintext upgrade on login.
- **Live Dashboard:** Displays total book stock, registered members, active issued loans, available copies, today's issues/returns, and overdue counts.
- **Master Data Management:** Full CRUD forms for **Categories**, **Authors**, **Publishers**, **Members**, and **Books**.
- **Transactional Book Issuing:** Issues a book to a verified member with a configurable due date (defaults to 14 days) and atomically decrements `available_copies`.
- **Transactional Book Returning & Fine Calculation:** Displays a member's unreturned books, computes overdue days and late fines (`$5.00/day`), marks `return_date`, and atomically increments `available_copies`.

## 5. Technology Stack

| Layer | Technology | Details |
|---|---|---|
| Language | Java (JDK 23) | Standard SE (`javax.swing`, `java.sql`, `javax.crypto`) |
| GUI Framework | Java Swing & AWT | `JFrame`, `JTabbedPane`, `JTable`, `GridBagLayout` |
| Database | MySQL 8.0 | `InnoDB` engine, `utf8mb4`, foreign keys & `CHECK` constraints |
| Database Connectivity | JDBC | MySQL Connector/J `9.4.0` (`lib/mysql-connector-j-9.4.0.jar`) |
| Build / IDE | `javac` CLI & IntelliJ IDEA | `.iml` + `.idea/` project metadata (compiles independently via `javac`) |

## 6. System Architecture

The codebase follows a three-layer desktop architecture (**GUI -> DAO -> Models/JDBC**):

```mermaid
flowchart LR
    GUI["Swing GUI Forms (com.library.gui)"] --> DAO["Data Access Objects (com.library.dao)"]
    DAO --> Models["Domain Models (com.library.models)"]
    DAO --> DB["DBConnection (JDBC / MySQL Connector/J)"]
    DB --> MySQL["MySQL 8.0 (library_db)"]
```

See [docs/SYSTEM_ARCHITECTURE.md](docs/SYSTEM_ARCHITECTURE.md) for component interactions and transaction flows.

## 7. Application Workflow

1. Launch `com.library.gui.LoginForm`.
2. Authenticate against `Users` in `library_db`.
3. `MainDashboardForm` opens with three tabs:
   - **Dashboard:** Live counts, quick actions, and today's activity summary.
   - **Master Data Management:** Launches `CategoryForm`, `AuthorForm`, `PublisherForm`, `MemberForm`, or `BookForm`.
   - **Borrowing & Returns:** Launches `IssueBookForm` or `ReturnBookForm`.
4. Issuing a book inserts a row into `Borrowings` (`return_date IS NULL`) and decrements `Books.available_copies` in one JDBC transaction.
5. Returning a book sets `Borrowings.return_date = CURDATE()` and increments `Books.available_copies` in one JDBC transaction.

## 8. Database Overview

The database `library_db` contains 7 normalized tables:
`Users`, `Categories`, `Authors`, `Publishers`, `Books`, `Members`, and `Borrowings`.

See [docs/DATABASE_DOCUMENTATION.md](docs/DATABASE_DOCUMENTATION.md) and [database/README.md](database/README.md) for full schemas, constraints, and the ER diagram.

## 9. Screenshots

No screenshots were bundled with the original project archive, and none have been fabricated. You can capture screenshots locally after launching `LoginForm` and `MainDashboardForm`.

## 10. Complete Project Folder Structure

```text
LibraryManagementSystem/
├── .env.example
├── .gitignore
├── DEPLOYMENT.md
├── LibraryManagementSystem.iml
├── README.md
├── .idea/
│   ├── .gitignore
│   ├── misc.xml
│   └── modules.xml
├── database/
│   ├── README.md
│   ├── schema.sql
│   ├── sample_data.sql
│   └── setup_user.sql
├── docs/
│   ├── DATABASE_DOCUMENTATION.md
│   ├── FUTURE_IMPROVEMENTS.md
│   ├── PROJECT_OVERVIEW.md
│   ├── PROJECT_REPORT.md
│   ├── REPOSITORY_AUDIT.md
│   ├── SECURITY_AUDIT.md
│   ├── SETUP_AND_INSTALLATION.md
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── TECHNICAL_DOCUMENTATION.md
│   ├── TESTING_AND_QA.md
│   └── USER_GUIDE.md
├── lib/
│   └── mysql-connector-j-9.4.0.jar
├── resources/
│   └── library_bg.png.jpg
├── src/
│   └── com/library/
│       ├── DBConnection.java
│       ├── dao/
│       │   ├── AuthorDAO.java
│       │   ├── BookDAO.java
│       │   ├── BorrowingDAO.java
│       │   ├── CategoryDAO.java
│       │   ├── DashboardDAO.java
│       │   ├── MemberDAO.java
│       │   ├── PublisherDAO.java
│       │   └── UserDAO.java
│       ├── gui/
│       │   ├── AuthorForm.java
│       │   ├── BookForm.java
│       │   ├── CategoryForm.java
│       │   ├── IssueBookForm.java
│       │   ├── LoginForm.java
│       │   ├── MainDashboardForm.java
│       │   ├── MemberForm.java
│       │   ├── PublisherForm.java
│       │   ├── ReturnBookForm.java
│       │   └── components/
│       │       ├── ComboItem.java
│       │       ├── NonEditableTableModel.java
│       │       ├── PromptPasswordField.java
│       │       └── PromptTextField.java
│       ├── models/
│       │   ├── Author.java
│       │   ├── Book.java
│       │   ├── Borrowing.java
│       │   ├── Category.java
│       │   ├── Member.java
│       │   └── Publisher.java
│       └── util/
│           ├── PasswordUtil.java
│           └── ValidationUtil.java
└── tests/
    └── com/library/
        ├── DatabaseIntegrationTest.java
        └── UnitTestRunner.java
```

## 11. Prerequisites

- **Java Development Kit (JDK):** JDK 23 (verified with Oracle JDK 23.0.1; compatible with JDK 17+)
- **MySQL Server & Client:** MySQL 8.0+ (verified with MySQL 8.0.46)
- **MySQL JDBC Driver:** Included at `lib/mysql-connector-j-9.4.0.jar`

## 12. Installation Instructions

1. Clone or extract the repository into a local folder (e.g., `D:\projects\LibraryManagementSystem`).
2. Verify Java and MySQL are installed:
   ```powershell
   javac -version
   java -version
   mysql --version
   ```
3. Follow [Database Setup](#13-database-setup) and [Configuration Instructions](#14-configuration-instructions).

## 13. Database Setup

1. Ensure the `MySQL80` Windows service is running.
2. Initialize the schema and sample data:
   ```powershell
   mysql -u root -p -e "SOURCE database/schema.sql; SOURCE database/sample_data.sql;"
   ```
3. *(Recommended)* Create a dedicated non-root database user for the application (see [database/setup_user.sql](database/setup_user.sql)):
   ```sql
   CREATE USER IF NOT EXISTS 'library_user'@'localhost' IDENTIFIED BY '<your_strong_password>';
   GRANT SELECT, INSERT, UPDATE, DELETE ON library_db.* TO 'library_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

## 14. Configuration Instructions

`DBConnection` reads database settings in this order:
1. JVM system properties (`-Ddb.url`, `-Ddb.user`, `-Ddb.password`)
2. OS environment variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`)
3. Local `.env` file in the project root

Create a `.env` file from the template:
```powershell
Copy-Item .env.example .env
```
Then edit `.env` with your local `DB_USER` and `DB_PASSWORD`. Never commit `.env`.

## 15. How to Run the Project

Compile the source files and launch the application from PowerShell:
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$src = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -cp "lib\mysql-connector-j-9.4.0.jar" -d out $src
java -cp "out;lib\mysql-connector-j-9.4.0.jar" com.library.gui.LoginForm
```

If using the sample seed data from `database/sample_data.sql`, you can log in with the demo account `admin` / `admin123` (change or remove this seed account for any non-local use).

## 16. How to Test the Project

Compile both `src/` and `tests/` into `out/`:
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Path src, tests -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -cp "lib\mysql-connector-j-9.4.0.jar" -d out $files
```

1. **Run Pure-Java Unit Tests (no database required):**
   ```powershell
   java -cp "out;lib\mysql-connector-j-9.4.0.jar" com.library.UnitTestRunner
   ```
2. **Verify Database Connectivity:**
   ```powershell
   java -cp "out;lib\mysql-connector-j-9.4.0.jar" com.library.DBConnection
   ```
3. **Run Live MySQL Integration Tests (requires initialized `library_db` and `.env` / env vars):**
   ```powershell
   java -cp "out;lib\mysql-connector-j-9.4.0.jar" com.library.DatabaseIntegrationTest
   ```

## 17. Implemented Modules

| Package / Class | Responsibility |
|---|---|
| `com.library.DBConnection` | Externalized JDBC connection management |
| `com.library.models.*` | Domain POJOs (`Author`, `Book`, `Borrowing`, `Category`, `Member`, `Publisher`) |
| `com.library.dao.*` | SQL persistence and transactional logic (`UserDAO`, `DashboardDAO`, CRUD & `BorrowingDAO`) |
| `com.library.gui.*` | Swing windows (`LoginForm`, `MainDashboardForm`, CRUD forms, `IssueBookForm`, `ReturnBookForm`) |
| `com.library.gui.components.*` | Custom Swing components (`PromptTextField`, `PromptPasswordField`, `ComboItem`, `NonEditableTableModel`) |
| `com.library.util.*` | Password hashing (`PasswordUtil`) and input validation (`ValidationUtil`) |

## 18. Known Limitations

- **Single-role authentication:** `Users` includes a `role` column in schema, but the GUI treats all authenticated users identically and does not include a user registration or role-management screen.
- **No search/filter bar in CRUD tables:** Only member ID lookup exists in `IssueBookForm` and `ReturnBookForm`.
- **Fines are not persisted:** `ReturnBookForm` calculates and displays overdue fines at return time, but no `fine_amount` or payment table exists in `Borrowings`.
- **No returned-loan history viewer:** `Borrowings` UI tables only list active loans (`return_date IS NULL`).
- **Missing icon PNGs:** `LoginForm` checks for `resources/icons/*.png` (absent in the original archive) and gracefully falls back to the `"📖"` emoji and blank icon padding.

## 19. Future Improvements

- Add search/filter fields on Books, Members, Authors, Publishers, and Borrowing History.
- Persist calculated fines and payment status in `Borrowings` or a `Fines` table.
- Add user management and role-based access control (Admin vs. Librarian).
- Package with Maven or Gradle for standardized dependency and test lifecycle management.

See [docs/FUTURE_IMPROVEMENTS.md](docs/FUTURE_IMPROVEMENTS.md) for details.

## 20. Documentation Links

- [Project Overview](docs/PROJECT_OVERVIEW.md)
- [System Architecture](docs/SYSTEM_ARCHITECTURE.md)
- [Technical Documentation](docs/TECHNICAL_DOCUMENTATION.md)
- [Database Documentation](docs/DATABASE_DOCUMENTATION.md)
- [Setup & Installation Guide](docs/SETUP_AND_INSTALLATION.md)
- [User Guide](docs/USER_GUIDE.md)
- [Testing & QA Report](docs/TESTING_AND_QA.md)
- [Security Audit](docs/SECURITY_AUDIT.md)
- [Repository Audit](docs/REPOSITORY_AUDIT.md)
- [Future Improvements](docs/FUTURE_IMPROVEMENTS.md)
- [Academic / Technical Project Report](docs/PROJECT_REPORT.md)
- [Deployment Guide](DEPLOYMENT.md)

## 21. Attribution and Project Ownership

This repository did **not** originate as a solo scratch-built project; it is a documented, cleaned-up continuation of an academic group project archive:

- **Original Application Implementation:** Core domain models (`Author`, `Book`, `Borrowing`, `Category`, `Member`, `Publisher`), initial Swing forms (`LoginForm`, `MainDashboardForm`, CRUD and issue/return screens), and initial DAO layer were created by the original academic project group (individual contributor names were not present in the source archive).
- **Subsequent Code Review & Cleanup:** Package alignment (`src/com/library/DBConnection.java`), removal of unused template/IDE/build artifacts (`Main.java`, `out/`, `.idea/workspace.xml`), and asset organization.
- **Database Setup & Security Improvements:** Reconstruction of `database/schema.sql`, `database/sample_data.sql`, and `database/setup_user.sql`; removal of hardcoded credentials via `.env` / environment-variable configuration (`.env.example`); and PBKDF2-HMAC-SHA256 password hashing with legacy migration.
- **Testing, Bug Fixes & Documentation:** Active-loan deletion guards, SQL stock bounds checks, read-only tables, duplicate-name ComboBox ID mapping, unified input validation, `UnitTestRunner` + `DatabaseIntegrationTest`, `DEPLOYMENT.md`, and `docs/*.md`.

## 22. License Information

No `LICENSE` file or explicit public-release permission from the original group contributors was included in the original project archive. **Before making a GitHub repository public**, confirm permission with the original contributors and add an appropriate `LICENSE` file.
