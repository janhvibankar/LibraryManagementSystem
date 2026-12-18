# Security Audit

## 1. Authentication and Authorization Review

- **Original State:** `UserDAO.authenticate` verified username and plaintext password via `SELECT * FROM Users WHERE username = ? AND password = ?`. No role-based authorization existed.
- **Current State:**
  - `UserDAO.authenticate` queries `SELECT password FROM Users WHERE username = ?` and verifies via `PasswordUtil.verifyPassword(...)`.
  - Still single-role at the UI layer: every authenticated user receives full `MainDashboardForm` access. Role-based access control (`Users.role`) is present in schema for future enforcement but not yet enforced in GUI screens.
  - No account lockout, rate limiting, or password-change/reset workflow exists in the UI.

## 2. SQL Injection Risks

- **Status: Low Risk (Protected via `PreparedStatement`).**
- Every parameterized query across `UserDAO`, `CategoryDAO`, `AuthorDAO`, `PublisherDAO`, `BookDAO`, `MemberDAO`, and `BorrowingDAO` uses `PreparedStatement` with `?` placeholders.
- `Statement` is used only for static parameterless queries (`SELECT * FROM ...`, `DashboardDAO` counts, `BookDAO.getAllBooksWithNames`, `BorrowingDAO.getAllIssuedBooks`).

## 3. Input Validation

- **Original State:** Validation existed primarily on `Add` actions; `Update` actions on `AuthorForm`, `PublisherForm`, `MemberForm`, and `CategoryForm` skipped empty-name checks. `BookForm` did not block zero/negative pages or quantity, `IssueBookForm` did not validate `dueDate >= issueDate`, and `JTable` cells were directly editable in the UI.
- **Remediation Applied:**
  - Added `ValidationUtil` (`isBlank`, `isValidEmail`, `parsePositiveInt`, `parseIsoDate`).
  - Enforced trimmed non-empty validation on both Add and Update across all master data forms.
  - Enforced `dueDate >= borrowDate` in both `IssueBookForm` and `BorrowingDAO.issueBook` (plus `CHECK (due_date >= borrow_date)` in SQL).
  - Replaced default `DefaultTableModel` with `NonEditableTableModel` across all 7 tabular forms.

## 4. Password Handling

- **Original State:** Plaintext passwords stored and compared directly in `Users`.
- **Remediation Applied:**
  - Implemented `PasswordUtil` using `PBKDF2WithHmacSHA256` (65,536 iterations, 16-byte `SecureRandom` salt, 256-bit key, constant-time `MessageDigest.isEqual`).
  - Implemented compatible migration in `UserDAO`: legacy plaintext records still verify once and are automatically re-hashed to `pbkdf2$...` on successful login.
  - Seeded `database/sample_data.sql` using a PBKDF2 hash rather than plaintext.

## 5. Credential Management

- **Original State:** `src/DBConnection.java` contained hardcoded `USER = "root"` and a hardcoded password literal, and `.gitignore` lacked `.env` exclusions.
- **Remediation Applied:**
  - Removed all hardcoded credentials from `DBConnection.java`.
  - Added system property, environment variable, and `.env` loading with explicit failure when credentials are missing.
  - Added `.env.example` template and ignored `.env` / `.env.*` in `.gitignore`.
  - Provided `database/setup_user.sql` for least-privilege MySQL credentials (`library_user` granted only DML on `library_db.*`).

## 6. Remaining Security Weaknesses & Recommendations

1. **Client-Side DB Credentials:** Thick-client JDBC apps require DB credentials on the workstation; migrate to a backend API tier if untrusted clients or internet access are ever needed.
2. **Enforce RBAC & Password Management:** Implement user registration/password-change screens and restrict admin operations by `Users.role`.
3. **TLS for Remote DB:** Set `useSSL=true&requireSSL=true` in `DB_URL` if connecting to a non-localhost MySQL server.
