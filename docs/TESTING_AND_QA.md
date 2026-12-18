# Testing and QA Report

## 1. Testing Approach

Testing is split into two automated pure-Java suites in `tests/com/library/` plus live Swing GUI smoke verification:
1. **Unit Testing (`com.library.UnitTestRunner`):** Exercises password hashing/migration, input validation, `ComboItem` key uniqueness, `NonEditableTableModel` cell protection, and overdue/fine calculations without requiring a running database.
2. **Database Integration Testing (`com.library.DatabaseIntegrationTest`):** Exercises live MySQL connectivity, PBKDF2 migration, CRUD across all DAOs, transactional issue/return workflows, inventory bounds, duplicate ISBN rejection, member deletion guards, and dashboard aggregations.
3. **GUI Verification:** Launching `LoginForm`, verifying live `admin` authentication, opening `MainDashboardForm`, and instantiating all 7 child forms (`DISPOSE_ON_CLOSE`) against the live `library_db` database.

---

## 2. Test Cases & Execution Results

### A. Build & Unit Tests (Executed on JDK 23.0.1)

| ID | Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| UT-01 | Full `src/` and `tests/` compilation via `javac` | Compiles cleanly with exit code 0 | Compiled with exit code 0 | **PASS** |
| UT-02 | `PasswordUtil` PBKDF2 hashing & random salts | `pbkdf2$` prefix, unique salts, verifies valid & rejects invalid passwords | Verified across 6 assertions | **PASS** |
| UT-03 | `PasswordUtil` legacy plaintext compatibility | Accepts matching legacy string, rejects mismatch | Verified | **PASS** |
| UT-04 | `ValidationUtil` blank, email, positive int, ISO date | Accepts valid inputs; rejects blanks, malformed emails, `<= 0`, bad dates | Verified across 12 assertions | **PASS** |
| UT-05 | `ComboItem` duplicate label ID isolation | Distinct IDs preserved for identical labels; `toString()` returns label | Verified | **PASS** |
| UT-06 | `NonEditableTableModel` read-only enforcement | `isCellEditable` returns `false` for all cells | Verified across 2 assertions | **PASS** |
| UT-07 | `ReturnBookForm` overdue days & `$5.00/day` fine math | `0` for today/future/negative; `4 * 5.0 = 20.0` for 4 days overdue | Verified across 6 assertions | **PASS** |

*Unit Test Summary: **28 passed, 0 failed.***

### B. Live Database & GUI Verification (Executed Against MySQL 8.0.46 `library_db`)

| ID | Test Case | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| IT-01 | `DBConnection.main` connectivity check | Connects to `library_db` via `.env` | `SUCCESS: Database connection established!` (`EXIT=0`) | **PASS** |
| IT-02 | `DatabaseIntegrationTest` full DAO & transaction suite | All CRUD, PBKDF2 migration, issue/return, inventory bounds, and member deletion checks pass | **29 passed, 0 failed** (`EXIT=0`) | **PASS** |
| GUI-01a | Instantiate and display `LoginForm` on EDT | Window opens (`Library Login`, `visible=true`) | `LOGIN_FORM_VISIBLE=true TITLE=Library Login` | **PASS** |
| GUI-01b | Authenticate seeded `admin` / `admin123` & open `MainDashboardForm` | `UserDAO.authenticate` succeeds and dashboard opens | `ADMIN_LOGIN_AUTH=true`, `DASHBOARD_VISIBLE=true` | **PASS** |
| GUI-02a | Instantiate all 7 child forms with live DB data | All forms open (`visible=true`) with `DISPOSE_ON_CLOSE` (`2`) | All 7 (`Category`, `Author`, `Publisher`, `Member`, `Book`, `IssueBook`, `ReturnBook`) opened (`VISIBLE=true`, `CLOSE_OP=2`) | **PASS** |
| GUI-03 | Automated clicking of every CRUD/Issue/Return Swing button | End-to-end UI button event automation | Not automated (underlying DAO workflows verified in `IT-02`; manual `LoginForm` -> `MainDashboardForm` verified by user) | **NOT VERIFIED (UI Automation)** |

---

## 3. Bugs Discovered During Audit & Fixes Implemented

| Bug | Root Cause | Fix Implemented |
|---|---|---|
| Hardcoded MySQL `root` credentials & wrong file path | `src/DBConnection.java` declared `package com.library;` at `src/` root with literal password | Relocated to `src/com/library/DBConnection.java`; loaded config from system properties / env vars / `.env` |
| Unused `src/Main.java` template broke JDK 23 compilation | Leftover IntelliJ Java 25 compact source file | Removed `src/Main.java` |
| Plaintext password verification | `UserDAO` queried `WHERE username = ? AND password = ?` | Implemented PBKDF2-HMAC-SHA256 in `PasswordUtil` with transparent migration in `UserDAO` |
| Hardcoded fake "Today's Activity" on Dashboard | `MainDashboardForm` rendered static HTML (`3 Books Issued...`) | Replaced with live `DashboardDAO` queries and auto-refresh on window focus |
| Member deletion corrupted active loans & inventory | `MemberDAO.deleteMember` deleted all `Borrowings` including `return_date IS NULL` | Blocked deletion when active loans exist (`hasActiveBorrowings` + `FOR UPDATE` check) |
| Book stock could go below 0 or above `quantity` | `BookDAO.updateAvailableCopies` lacked bounds checks | Added `available_copies + ? >= 0` / `<= quantity` SQL guards |
| `ReturnBookForm` cleared `txtMemberId` before reloading loans | `handleReturnBook` called `clearFields()` before `lookupMemberAndBooks()` | Added `clearLoanSelection()` preserving `txtMemberId` during post-return refresh |
| Duplicate names overwrote IDs in ComboBoxes | `BookForm` & `IssueBookForm` keyed `HashMap<String, Integer>` by display string | Replaced with `JComboBox<ComboItem>` storing `(id, label)` |
| Editable `JTable` cells & missing Update validation | Default `DefaultTableModel` allowed inline edits; Update skipped empty/email checks | Added `NonEditableTableModel` and unified Add/Update validation via `ValidationUtil` |
| Unclosed `ResultSet`s & child windows staying in memory | Missing try-with-resources on `ResultSet`; default `HIDE_ON_CLOSE` | Wrapped `ResultSet`s in try-with-resources; set `DISPOSE_ON_CLOSE` on all child forms |

---

## 4. Remaining Issues

- **Login Error Masking:** `UserDAO.authenticate` catches `SQLException` and returns `false`, so database connection failures appear to the user as `"Invalid Username or Password."` in `LoginForm`.
- **Interactive UI Automation:** Individual Swing button clicks (`Add`, `Update`, `Delete`, `Issue Book`, `Return Book`) were verified at the DAO/transaction level (`IT-02`) and form-instantiation level (`GUI-02a`), not via automated Swing robot clicks.
- **Missing Icons:** `LoginForm` references `resources/icons/{library_icon,user_icon,lock_icon}.png`, which were not present in the original archive; fallback rendering (`📖` emoji and blank icon padding) is active.
