# Future Improvements

## Current Limitations

- No search or filter bar on Books, Members, Authors, Publishers, or Borrowings tables.
- Overdue fines are displayed during return confirmation (`$5.00/day`) but are not stored in the database.
- Returned loan history (`return_date IS NOT NULL`) is stored in `Borrowings` but has no viewer in the GUI.
- Single administrative UI without user registration, password change, or role-based permissions.
- No automated GUI integration tests or Maven/Gradle build wrapper.

## Planned / Recommended Improvements

### 1. Functional Enhancements
- **Search & Filtering:** Add live `TableRowSorter` search bars (by book title, ISBN, author, member name, or email) across all CRUD windows.
- **Loan History & Reports:** Add a Borrowing History tab/window displaying returned vs. active vs. overdue loans with CSV export.
- **Fine Persistence & Configuration:** Add a `fine_amount DECIMAL(10,2)` (and `fine_paid` flag) column to `Borrowings` and make `FINE_PER_DAY` configurable.
- **User Management & RBAC:** Build a user management window for creating staff/librarian accounts and enforcing `Users.role` permissions.

### 2. Performance Improvements
- Introduce a lightweight connection pool (e.g., HikariCP) instead of opening a fresh `DriverManager` connection per DAO call.
- Execute database queries off the Swing Event Dispatch Thread using `SwingWorker` so large catalogs never freeze the UI.

### 3. Security Improvements
- Add password-change and admin-assisted password-reset flows in the UI.
- Support TLS (`useSSL=true&requireSSL=true`) when connecting to remote MySQL hosts.
- Log authentication failures and administrative mutations to an audit table.

### 4. UI / UX Improvements
- Unify color themes and button styling across all forms (currently `MainDashboardForm` uses dark navy while CRUD forms use light blue).
- Bundle missing PNG icons (`library_icon.png`, `user_icon.png`, `lock_icon.png`) or remove unused icon lookups in `LoginForm`, and use `resources/library_bg.png.jpg` intentionally or remove it.
- Refresh `BookForm` dropdowns dynamically if Categories/Authors/Publishers are modified while `BookForm` is open.

### 5. Build & Scalability Improvements
- Adopt **Maven** or **Gradle** (`pom.xml` / `build.gradle`) with JUnit 5 and Testcontainers for reproducible CI builds.
- For multi-branch or web access, decouple the Swing client from direct MySQL JDBC by introducing a REST API service layer.
