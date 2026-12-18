# Database Documentation

## Database Overview

- **Engine:** MySQL 8.0 (`InnoDB`, `utf8mb4_unicode_ci`)
- **Database Name:** `library_db`
- **Schema Script:** [database/schema.sql](../database/schema.sql)
- **Seed Script:** [database/sample_data.sql](../database/sample_data.sql)

## Entity-Relationship Diagram

```mermaid
erDiagram
    Users {
        int user_id PK
        varchar username UK
        varchar password
        varchar role
        timestamp created_at
    }
    Categories {
        int category_id PK
        varchar category_name UK
        enum status
    }
    Authors {
        int author_id PK
        varchar name
        varchar address
        varchar phone_number
    }
    Publishers {
        int publisher_id PK
        varchar name UK
        varchar address
        varchar phone_number
    }
    Books {
        int book_id PK
        varchar book_name
        int category_id FK
        int author_id FK
        int publisher_id FK
        text contents
        int no_of_pages
        varchar edition
        varchar isbn UK
        int quantity
        int available_copies
    }
    Members {
        int member_id PK
        varchar name
        varchar address
        varchar phone_number
        varchar email
    }
    Borrowings {
        int borrow_id PK
        int book_id FK
        int member_id FK
        date borrow_date
        date due_date
        date return_date
    }

    Categories ||--o{ Books : categorizes
    Authors ||--o{ Books : writes
    Publishers ||--o{ Books : publishes
    Books ||--o{ Borrowings : loaned_in
    Members ||--o{ Borrowings : borrows
```

## Tables, Columns, Data Types & Constraints

### 1. `Users`
| Column | Type | Constraints | Notes |
|---|---|---|---|
| `user_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Internal user ID |
| `username` | `VARCHAR(100)` | `NOT NULL UNIQUE` | Login identifier |
| `password` | `VARCHAR(255)` | `NOT NULL` | PBKDF2 hash (`pbkdf2$...`) |
| `role` | `VARCHAR(50)` | `NOT NULL DEFAULT 'ADMIN'` | Reserved for future RBAC |
| `created_at` | `TIMESTAMP` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | Audit timestamp |

### 2. `Categories`
| Column | Type | Constraints | Notes |
|---|---|---|---|
| `category_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Referenced by `Books` |
| `category_name` | `VARCHAR(100)` | `NOT NULL UNIQUE` | Unique category label |
| `status` | `ENUM('Active','Inactive')` | `NOT NULL DEFAULT 'Active'` | Status dropdown values |

### 3. `Authors`
| Column | Type | Constraints | Notes |
|---|---|---|---|
| `author_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Referenced by `Books` |
| `name` | `VARCHAR(150)` | `NOT NULL` | Indexed (`idx_authors_name`) |
| `address` | `VARCHAR(255)` | Nullable | Author address |
| `phone_number` | `VARCHAR(30)` | Nullable | Contact number |

### 4. `Publishers`
| Column | Type | Constraints | Notes |
|---|---|---|---|
| `publisher_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Referenced by `Books` |
| `name` | `VARCHAR(150)` | `NOT NULL UNIQUE` | Unique publisher name |
| `address` | `VARCHAR(255)` | Nullable | Publisher address |
| `phone_number` | `VARCHAR(30)` | Nullable | Contact number |

### 5. `Books`
| Column | Type | Constraints | Notes |
|---|---|---|---|
| `book_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Referenced by `Borrowings` |
| `book_name` | `VARCHAR(255)` | `NOT NULL` | Indexed (`idx_books_name`) |
| `category_id` | `INT` | `NOT NULL`, FK -> `Categories(category_id)` | `ON UPDATE CASCADE ON DELETE RESTRICT` |
| `author_id` | `INT` | `NOT NULL`, FK -> `Authors(author_id)` | `ON UPDATE CASCADE ON DELETE RESTRICT` |
| `publisher_id` | `INT` | `NOT NULL`, FK -> `Publishers(publisher_id)` | `ON UPDATE CASCADE ON DELETE RESTRICT` |
| `contents` | `TEXT` | Nullable | Book synopsis / contents |
| `no_of_pages` | `INT` | `NOT NULL`, `CHECK (no_of_pages > 0)` | Page count |
| `edition` | `VARCHAR(50)` | Nullable | Edition label |
| `isbn` | `VARCHAR(50)` | `NOT NULL UNIQUE` | Unique ISBN |
| `quantity` | `INT` | `NOT NULL`, `CHECK (quantity >= 0)` | Total owned copies |
| `available_copies` | `INT` | `NOT NULL`, `CHECK (available_copies >= 0 AND available_copies <= quantity)` | Copies currently on shelf |

### 6. `Members`
| Column | Type | Constraints | Notes |
|---|---|---|---|
| `member_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Referenced by `Borrowings` |
| `name` | `VARCHAR(150)` | `NOT NULL` | Indexed (`idx_members_name`) |
| `address` | `VARCHAR(255)` | Nullable | Member address |
| `phone_number` | `VARCHAR(30)` | Nullable | Contact phone |
| `email` | `VARCHAR(150)` | Nullable | Contact email |

### 7. `Borrowings`
| Column | Type | Constraints | Notes |
|---|---|---|---|
| `borrow_id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | Loan ID |
| `book_id` | `INT` | `NOT NULL`, FK -> `Books(book_id)` | `ON UPDATE CASCADE ON DELETE RESTRICT` |
| `member_id` | `INT` | `NOT NULL`, FK -> `Members(member_id)` | `ON UPDATE CASCADE ON DELETE RESTRICT` |
| `borrow_date` | `DATE` | `NOT NULL` | Date issued |
| `due_date` | `DATE` | `NOT NULL`, `CHECK (due_date >= borrow_date)` | Expected return date |
| `return_date` | `DATE` | Nullable (`NULL` while active) | Indexed (`idx_borrowings_return_date`) |

## Important SQL Queries Used by the Application

1. **Joined Book Catalog (`BookDAO.getAllBooksWithNames`):**
   ```sql
   SELECT b.book_id, b.book_name, c.category_name, a.name AS author_name, p.name AS publisher_name,
          b.contents, b.no_of_pages, b.edition, b.isbn, b.quantity, b.available_copies,
          b.category_id, b.author_id, b.publisher_id
   FROM Books b
   JOIN Categories c ON b.category_id = c.category_id
   JOIN Authors a ON b.author_id = a.author_id
   JOIN Publishers p ON b.publisher_id = p.publisher_id;
   ```
2. **Active Member Loans (`BorrowingDAO.getBorrowedBooksByMemberId`):**
   ```sql
   SELECT b.borrow_id, m.name, bk.book_name, b.borrow_date, b.due_date, bk.book_id
   FROM Borrowings b
   JOIN Members m ON b.member_id = m.member_id
   JOIN Books bk ON b.book_id = bk.book_id
   WHERE b.member_id = ? AND b.return_date IS NULL;
   ```
3. **Atomic Stock Guard (`BookDAO.updateAvailableCopies`):**
   ```sql
   -- On Issue (change = -1)
   UPDATE Books SET available_copies = available_copies + ? WHERE book_id = ? AND available_copies + ? >= 0;
   -- On Return (change = +1)
   UPDATE Books SET available_copies = available_copies + ? WHERE book_id = ? AND available_copies + ? <= quantity;
   ```
4. **Safe Member Deletion Check (`MemberDAO.deleteMember`):**
   - Queries `SELECT COUNT(*) FROM Borrowings WHERE member_id = ? AND return_date IS NULL FOR UPDATE` and refuses deletion if active loans exist.
