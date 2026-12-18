# Database Scripts

This directory contains the MySQL 8.0 schema and seed scripts reconstructed and verified against the application's DAO layer (`src/com/library/dao/*.java`).

## Files

| File | Purpose |
|---|---|
| `schema.sql` | Creates the `library_db` database and all 7 tables (`Users`, `Categories`, `Authors`, `Publishers`, `Books`, `Members`, `Borrowings`) with foreign keys, indexes, and `CHECK` constraints. |
| `sample_data.sql` | Inserts sample categories, authors, publishers, books, members, borrowing transactions (including one overdue sample loan), and one demo admin user. |
| `setup_user.sql` | Template SQL script for creating a least-privilege MySQL user (`library_user@localhost`) restricted to `library_db`. |

## Quick Initialization (Windows PowerShell)

1. Run `schema.sql` and `sample_data.sql` in MySQL:
   ```powershell
   & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "SOURCE database/schema.sql; SOURCE database/sample_data.sql;"
   ```
2. (Recommended) Create a dedicated application user instead of using `root`:
   ```sql
   CREATE USER IF NOT EXISTS 'library_user'@'localhost' IDENTIFIED BY '<your_strong_password>';
   GRANT SELECT, INSERT, UPDATE, DELETE ON library_db.* TO 'library_user'@'localhost';
   FLUSH PRIVILEGES;
   ```
3. Copy `.env.example` to `.env` in the repository root and fill in `DB_USER` and `DB_PASSWORD`.

## Demo Seed Account

For local development testing, `sample_data.sql` seeds one account using a PBKDF2-HMAC-SHA256 hash:
- **Username:** `admin`
- **Password:** `admin123` (demo seed only — replace or delete before any shared deployment)

To generate a new PBKDF2 hash for another password:
```powershell
javac -d out src/com/library/util/PasswordUtil.java
java -cp out com.library.util.PasswordUtil "yourNewPassword"
```
