# Technical Documentation

## Technologies and Frameworks

- **Java SE (JDK 23):** Standard language and runtime (`java.sql`, `java.time`, `javax.crypto`, `javax.swing`, `java.awt`).
- **Java Swing:** Desktop GUI toolkit using `BorderLayout`, `GridBagLayout`, `FlowLayout`, `BoxLayout`, `GridLayout`, `JTable`, `JComboBox`, and `JOptionPane`.
- **MySQL Connector/J 9.4.0:** Type-4 JDBC driver bundled in `lib/mysql-connector-j-9.4.0.jar`.

## Application Structure

| Package | Purpose |
|---|---|
| `com.library` | `DBConnection` (externalized configuration and JDBC connection factory) |
| `com.library.models` | Data transfer / entity classes (`Author`, `Book`, `Borrowing`, `Category`, `Member`, `Publisher`) |
| `com.library.dao` | SQL persistence classes (`AuthorDAO`, `BookDAO`, `BorrowingDAO`, `CategoryDAO`, `DashboardDAO`, `MemberDAO`, `PublisherDAO`, `UserDAO`) |
| `com.library.gui` | Top-level Swing frames (`LoginForm`, `MainDashboardForm`, CRUD and transaction forms) |
| `com.library.gui.components` | Custom Swing widgets (`PromptTextField`, `PromptPasswordField`, `ComboItem`, `NonEditableTableModel`) |
| `com.library.util` | `PasswordUtil` (PBKDF2 hashing) and `ValidationUtil` (input parsing and checks) |

## Module Descriptions & Important Classes

### `DBConnection` (`src/com/library/DBConnection.java`)
- Resolves `DB_URL`, `DB_USER`, and `DB_PASSWORD` from:
  1. JVM system properties (`db.url`, `db.user`, `db.password`)
  2. OS environment variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`)
  3. Local `.env` file parsed by `loadDotEnv()`
- Fails explicitly with a `SQLException` if `DB_USER` or `DB_PASSWORD` is missing.
- Includes `main(String[] args)` for CLI database connectivity verification.

### `PasswordUtil` (`src/com/library/util/PasswordUtil.java`)
- Implements `PBKDF2WithHmacSHA256` with 65,536 iterations, 16-byte `SecureRandom` salt, and 256-bit key length (`pbkdf2$<iterations>$<salt>$<hash>`).
- Uses constant-time `MessageDigest.isEqual` comparison.
- Supports verifying legacy plaintext entries during migration in `UserDAO.authenticate(...)`.

### `ValidationUtil` (`src/com/library/util/ValidationUtil.java`)
- `isBlank(String)` — null/whitespace check.
- `isValidEmail(String)` — permits empty optional email or checks standard `user@domain.tld` format.
- `parsePositiveInt(String)` — returns `Integer > 0` or `null`.
- `parseIsoDate(String)` — parses `yyyy-MM-dd` into `LocalDate` or returns `null`.

### `ComboItem` & `NonEditableTableModel` (`src/com/library/gui/components/`)
- `ComboItem(int id, String label)` pairs database primary keys with display labels inside `JComboBox<ComboItem>`, preventing ID collisions when two records share a name.
- `NonEditableTableModel` overrides `isCellEditable(int, int)` to return `false` across all `JTable` screens.

### DAO Layer (`src/com/library/dao/`)
- `UserDAO`: Authenticates users and upgrades legacy plaintext passwords to PBKDF2 upon successful login.
- `DashboardDAO`: Aggregates total stock, available stock, member count, active issued loans, issued today, returned today, and overdue loans.
- `CategoryDAO`, `AuthorDAO`, `PublisherDAO`: Standard `PreparedStatement` / `Statement` CRUD with `RETURN_GENERATED_KEYS`.
- `MemberDAO`: CRUD + `hasActiveBorrowings(int)` + transactional `deleteMember(int)` that refuses deletion if `return_date IS NULL` rows exist and cleans up returned history before deleting the member.
- `BookDAO`: CRUD + `getAllBooksWithNames()` (joins `Categories`, `Authors`, `Publishers`) + `updateAvailableCopies(Connection, int, int)` enforcing inventory bounds.
- `BorrowingDAO`: Transactional `issueBook(Borrowing)` and `returnBookTransaction(int borrowId, int bookId)` sharing a single JDBC `Connection` with `BookDAO.updateAvailableCopies(...)`.

## Execution Workflow

1. `LoginForm.main(String[])` applies the system Look & Feel and schedules `new LoginForm()` on the Swing Event Dispatch Thread (`SwingUtilities.invokeLater`).
2. `LoginForm` validates non-empty credentials and invokes `UserDAO.authenticate(username, password)`.
3. On success, `LoginForm` opens `MainDashboardForm` and calls `dispose()`.
4. `MainDashboardForm` queries `DashboardDAO` and opens child `JFrame` forms (`DISPOSE_ON_CLOSE`) when quick-action or tab buttons are clicked.

## Error Handling

- **Database Errors:** DAOs catch `SQLException`, log diagnostic details to `System.err`, roll back active transactions where applicable, and return `false` / empty collections / `0` so the GUI can show user-friendly `JOptionPane` alerts without crashing.
- **Validation Errors:** GUI handlers validate required text fields, email syntax, positive integers, ISO dates, and `dueDate >= borrowDate` before issuing SQL calls.
- **Resource Management:** Connections, statements, and result sets are managed via `try-with-resources` (or explicit `finally` reset of `autoCommit` + `close()` in multi-statement transactions).
