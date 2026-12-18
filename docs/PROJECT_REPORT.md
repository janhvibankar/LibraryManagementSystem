# Project Report: Library Management System

## Abstract

This report documents the architecture, database design, implementation, security audit, testing, and repository preparation of the **Library Management System (LMS)**—a desktop application built with **Java (JDK 23)**, **Java Swing**, and **MySQL 8.0** via **JDBC**. Following an end-to-end audit of an academic group project archive, critical bugs in transaction safety, inventory bounds, member deletion integrity, input validation, credential management, and password storage were resolved, missing database scripts were reconstructed from source queries, and a full technical documentation and test suite were added.

---

## 1. Introduction

Libraries require accurate tracking of book inventories, reference metadata (categories, authors, publishers), registered members, and circulation records. The Library Management System provides an intuitive graphical desktop interface for library personnel to perform daily catalog and borrowing operations backed by a normalized relational database.

## 2. Problem Definition

Manual record-keeping or unvalidated spreadsheets suffer from:
- Synchronization errors between total book quantity and copies currently available on shelves.
- Inability to enforce referential integrity across books, authors, publishers, categories, and loans.
- Error-prone manual calculation of overdue days and late fees.
- Lack of transactional guarantees when issuing or returning books.

## 3. Objectives

1. Provide authenticated desktop access for library administrators.
2. Support full CRUD operations for Categories, Authors, Publishers, Members, and Books.
3. Guarantee atomic inventory updates during book issue and return transactions.
4. Automatically compute overdue days and late fines during book returns.
5. Eliminate hardcoded secrets, plaintext password checks, and repository clutter so the codebase is portfolio-ready.

## 4. Existing System

In traditional manual or basic file-based library systems, librarians maintain physical ledgers or standalone spreadsheets. Searching active loans by member, verifying stock availability before issuing, and ensuring deleted records do not orphan active loans are slow and error-prone.

## 5. Proposed System

The implemented system uses a **three-layer Java desktop architecture** (Swing GUI -> DAO -> MySQL 8.0) with:
- Normalized relational storage (`InnoDB` with foreign keys and `CHECK` constraints).
- Transactional JDBC updates (`autoCommit = false`, `commit()`, `rollback()`) for issuing, returning, and safe member deletion.
- Environment-based configuration (`.env` / OS environment variables / JVM properties) and PBKDF2 password hashing.

## 6. Requirements Analysis

### Functional Requirements
- Staff login authentication (`LoginForm` -> `UserDAO`).
- Live dashboard summary metrics and daily activity counts (`MainDashboardForm` -> `DashboardDAO`).
- CRUD management for Categories, Authors, Publishers, Members, and Books.
- Book issuing (`IssueBookForm`) and returning with overdue fine calculation (`ReturnBookForm`).

### Non-Functional Requirements
- **Reliability:** Atomic transactions and SQL bounds checks prevent negative or inflated `available_copies`.
- **Security:** `PreparedStatement` parameterization, PBKDF2-HMAC-SHA256 password hashing, and zero hardcoded credentials.
- **Portability:** Compiles and runs directly on Windows/macOS/Linux with JDK 17+ and MySQL 8.0 without requiring an IDE.

## 7. Feasibility Study

- **Technical Feasibility:** Built on standard Java SE (`javax.swing`, `java.sql`, `javax.crypto`) and MySQL Connector/J `9.4.0`, requiring no paid licenses or complex infrastructure.
- **Operational Feasibility:** Simple tabbed navigation and form/table split layouts minimize training overhead for library staff.
- **Economic Feasibility:** Uses open-source/free community editions of Java, MySQL Community Server, and JDBC drivers.

## 8. System Architecture

The system separates UI presentation (`com.library.gui`), data access (`com.library.dao`), domain models (`com.library.models`), utilities (`com.library.util`), and JDBC configuration (`com.library.DBConnection`). See [SYSTEM_ARCHITECTURE.md](SYSTEM_ARCHITECTURE.md) for architecture and sequence diagrams.

## 9. Module Descriptions

- **Authentication Module (`LoginForm`, `UserDAO`, `PasswordUtil`):** Validates credentials against `Users` and upgrades legacy plaintext rows to PBKDF2 hashes on login.
- **Dashboard Module (`MainDashboardForm`, `DashboardDAO`):** Displays total books, registered members, active issued books, available stock, today's issues/returns, and overdue counts.
- **Master Data Modules (`CategoryForm`, `AuthorForm`, `PublisherForm`, `MemberForm`, `BookForm` + corresponding DAOs):** Manage catalog entities and members with read-only tables and unified input validation.
- **Circulation Modules (`IssueBookForm`, `ReturnBookForm`, `BorrowingDAO`):** Execute transactional loan creation, active loan lookup by member, and book returns with `$5.00/day` overdue fine computation.

## 10. Database Design

The `library_db` schema defines 7 tables (`Users`, `Categories`, `Authors`, `Publishers`, `Books`, `Members`, `Borrowings`) with `PRIMARY KEY`, `UNIQUE`, `FOREIGN KEY`, and `CHECK` constraints. See [DATABASE_DOCUMENTATION.md](DATABASE_DOCUMENTATION.md) for the ER diagram and column specifications.

## 11. Implementation Details

- **Externalized Configuration:** `DBConnection` resolves `DB_URL`, `DB_USER`, and `DB_PASSWORD` from `-D` flags, environment variables, or `.env`.
- **Safe ComboBox Mapping:** `ComboItem(id, label)` prevents ID collisions when two books/authors/publishers share a display name.
- **Inventory & Deletion Integrity:** `BookDAO.updateAvailableCopies` guards `0 <= available_copies <= quantity`, and `MemberDAO.deleteMember` blocks deletion while active loans exist.

## 12. Testing and Results

- **Compilation & Unit Tests:** All `src/` and `tests/` files compiled on JDK `23.0.1` (`javac`), and all **28/28** unit tests in `UnitTestRunner` passed.
- **Live DB & GUI Verification:** `DBConnection` connected to local MySQL `8.0.46` (`library_db`), all **29/29** live integration tests in `DatabaseIntegrationTest` passed, and `LoginForm`, `admin` authentication, `MainDashboardForm`, and all 7 child Swing forms launched cleanly against `library_db` (see [TESTING_AND_QA.md](TESTING_AND_QA.md)).

## 13. Limitations

- No search/filter input on CRUD tables.
- Calculated overdue fines are not persisted to a database column.
- No returned-loan history viewer in the GUI.
- No in-app user registration or role-based access control.

## 14. Future Scope

- Add table search/filtering (`TableRowSorter`) and CSV/PDF reporting.
- Persist fines and payment status in the database.
- Implement user management and RBAC using `Users.role`.
- Migrate build configuration to Maven/Gradle with automated JUnit + Testcontainers CI.

## 15. Conclusion

Through systematic source inspection, bug remediation, schema reconstruction, live MySQL verification, and documentation, the academic group-developed Library Management System has been cleaned, secured, tested, and prepared for maintainable local execution and GitHub presentation (pending original contributor permission/license selection for public release).

## 16. References

- Oracle Java SE 23 Documentation (`javax.swing`, `java.sql`, `javax.crypto`)
- MySQL 8.0 Reference Manual (`InnoDB`, `CHECK` constraints, `PBKDF2` / `caching_sha2_password`)
- MySQL Connector/J 9.4.0 Developer Guide
