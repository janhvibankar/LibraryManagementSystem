# System Architecture

## Overall Architecture

The Library Management System implements a **three-layer desktop architecture**:

1. **Presentation Layer (`com.library.gui`, `com.library.gui.components`)** — Swing `JFrame` forms and reusable UI components (`PromptTextField`, `PromptPasswordField`, `ComboItem`, `NonEditableTableModel`).
2. **Data Access & Business Logic Layer (`com.library.dao`, `com.library.util`)** — JDBC-based DAOs handling SQL queries, transaction boundaries, password hashing (`PasswordUtil`), and input validation (`ValidationUtil`).
3. **Domain Model & Connectivity Layer (`com.library.models`, `com.library.DBConnection`)** — Plain Java objects (`Author`, `Book`, `Borrowing`, `Category`, `Member`, `Publisher`) and externalized JDBC connection management.

```mermaid
flowchart TD
    User["Library Staff"] --> Login["LoginForm (Entry Point)"]
    Login -->|"UserDAO.authenticate"| DBConn["DBConnection"]
    Login -->|"On Success"| Dash["MainDashboardForm"]

    Dash -->|"DashboardDAO"| DBConn
    Dash --> CatForm["CategoryForm"]
    Dash --> AuthForm["AuthorForm"]
    Dash --> PubForm["PublisherForm"]
    Dash --> MemForm["MemberForm"]
    Dash --> BookForm["BookForm"]
    Dash --> IssueForm["IssueBookForm"]
    Dash --> ReturnForm["ReturnBookForm"]

    CatForm --> CatDAO["CategoryDAO"]
    AuthForm --> AuthDAO["AuthorDAO"]
    PubForm --> PubDAO["PublisherDAO"]
    MemForm --> MemDAO["MemberDAO"]
    BookForm --> BookDAO["BookDAO"]
    IssueForm --> BorrowDAO["BorrowingDAO"]
    ReturnForm --> BorrowDAO
    BorrowDAO --> BookDAO

    CatDAO --> DBConn
    AuthDAO --> DBConn
    PubDAO --> DBConn
    MemDAO --> DBConn
    BookDAO --> DBConn
    BorrowDAO --> DBConn

    DBConn --> MySQL[("MySQL 8.0 - library_db")]
```

## Application Components

- **`MainDashboardForm`**: Central hub hosting three `JTabbedPane` tabs (*Dashboard*, *Master Data Management*, *Borrowing & Returns*) and a *File* menu (*Refresh Dashboard*, *Logout*). Refreshes metrics automatically on `windowGainedFocus`.
- **Master Data Forms**: Independent `JFrame` windows (`DISPOSE_ON_CLOSE`) following a consistent split-pane layout: input form on the left (`WEST`) and read-only `JTable` on the right (`CENTER`).
- **Transaction Forms**: `IssueBookForm` and `ReturnBookForm` coordinate lookups across `MemberDAO`, `BookDAO`, and `BorrowingDAO`.

## Component Interactions & Data Flow (Issue / Return)

```mermaid
sequenceDiagram
    participant Staff as Library Staff
    participant UI as IssueBookForm
    participant MDAO as MemberDAO
    participant BDAO as BorrowingDAO
    participant BKDAO as BookDAO
    participant DB as MySQL (library_db)

    Staff->>UI: Enter Member ID
    UI->>MDAO: getMemberById(memberId)
    MDAO->>DB: SELECT * FROM Members WHERE member_id = ?
    DB-->>UI: Populate Member Name

    Staff->>UI: Select Book & Dates, Click Issue
    UI->>BDAO: issueBook(Borrowing)
    BDAO->>DB: BEGIN TRANSACTION (autoCommit = false)
    BDAO->>DB: INSERT INTO Borrowings (...)
    BDAO->>BKDAO: updateAvailableCopies(conn, bookId, -1)
    BKDAO->>DB: UPDATE Books SET available_copies = available_copies - 1 WHERE book_id = ? AND available_copies - 1 >= 0
    alt Both updates succeed
        BDAO->>DB: COMMIT
        BDAO-->>UI: true (refresh book dropdown & active issues table)
    else Constraint or SQL failure
        BDAO->>DB: ROLLBACK
        BDAO-->>UI: false (show error message)
    end
```

## Transaction & Concurrency Model

- **Single-operation CRUD** methods use `try (Connection conn = DBConnection.getConnection())` with default auto-commit mode.
- **Multi-step workflows** (`BorrowingDAO.issueBook`, `BorrowingDAO.returnBookTransaction`, and `MemberDAO.deleteMember`) share one `Connection` with `conn.setAutoCommit(false)`, explicit `commit()`, and `rollback()` in error/guard paths.
- **Inventory Guard**: `BookDAO.updateAvailableCopies` enforces `0 <= available_copies <= quantity` directly in the SQL `WHERE` clause so concurrent or invalid transactions cannot drive stock negative or above `quantity`.
