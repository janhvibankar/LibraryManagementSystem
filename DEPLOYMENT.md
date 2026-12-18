# Deployment Guide

## 1. Deployment Context

This application is a **Java Swing desktop client** designed to run locally on a workstation (Windows, macOS, or Linux with a desktop display) and connect directly over JDBC to a **MySQL 8.0** database server.

Because it is a thick-client desktop GUI using direct JDBC connections rather than a web server or REST API, "deployment" refers to distributing the compiled JAR/classes to staff workstations connected to a shared or local MySQL instance.

---

## 2. Deployment Prerequisites

- **Workstation:** Java Runtime Environment (JRE/JDK 17 or newer; tested on JDK 23.0.1) with graphical display support.
- **Database Server:** MySQL 8.0+ reachable over TCP (port `3306` by default).
- **Driver:** `lib/mysql-connector-j-9.4.0.jar`.

---

## 3. Configuration Requirements

The application reads database connection parameters from JVM system properties, OS environment variables, or a local `.env` file in the working directory:

| Variable | System Property | Required | Example |
|---|---|---|---|
| `DB_URL` | `db.url` | No (has localhost default) | `jdbc:mysql://db-host:3306/library_db?useSSL=true&serverTimezone=UTC` |
| `DB_USER` | `db.user` | **Yes** | `library_user` |
| `DB_PASSWORD` | `db.password` | **Yes** | *(strong secret)* |

---

## 4. Database Hosting Considerations

1. **Dedicated Least-Privilege User:** Create a dedicated MySQL account with only `SELECT, INSERT, UPDATE, DELETE` on `library_db.*` (see [database/setup_user.sql](database/setup_user.sql)). Never deploy with `root`.
2. **Schema Initialization:** Run [database/schema.sql](database/schema.sql) once on the target MySQL server. Do **not** run `database/sample_data.sql` in production without removing or replacing the demo `admin` seed user.
3. **Network & TLS:** If the MySQL server is on a separate host over a LAN/WAN, enable TLS (`useSSL=true&requireSSL=true` in `DB_URL`) and restrict firewall access on port `3306` to authorized client workstations.
4. **Backups:** Schedule regular `mysqldump` backups of `library_db`.

---

## 5. Deployment Procedure (Packaged Runnable Directory)

1. Compile the application sources:
   ```powershell
   New-Item -ItemType Directory -Force -Path out | Out-Null
   $src = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
   javac -cp "lib\mysql-connector-j-9.4.0.jar" -d out $src
   ```
2. *(Optional)* Package compiled classes into a JAR:
   ```powershell
   jar --create --file LibraryManagementSystem.jar --main-class com.library.gui.LoginForm -C out .
   ```
3. Distribute `LibraryManagementSystem.jar` (or `out/`), `lib/mysql-connector-j-9.4.0.jar`, and a workstation-specific `.env` file (created from `.env.example`) into the target directory.
4. Launch with:
   ```powershell
   java -cp "LibraryManagementSystem.jar;lib\mysql-connector-j-9.4.0.jar" com.library.gui.LoginForm
   ```

---

## 6. Production Security Considerations

- **No Direct Internet Exposure of MySQL:** Never expose port `3306` to the public internet.
- **Account Provisioning:** Because the application currently has no user-registration UI, create staff accounts via `PasswordUtil` + `INSERT INTO Users (username, password, role) VALUES (?, ?, ?)` rather than inserting plaintext passwords.
- **Audit Logging:** Application-level audit trails and role-based permissions are not yet implemented; rely on MySQL access controls and workstation OS accounts until RBAC is added.

---

## 7. Deployment Limitations

- **Direct JDBC Architecture:** Database credentials reside on the client workstation (`.env` or environment variables), making this architecture suitable only for trusted internal/campus networks, not untrusted public clients.
- **Single-User Concurrency:** Optimistic/pessimistic locking is enforced at the row level for `Books.available_copies` during issue/return transactions, but open Swing tables (`BookForm`, `MemberForm`, `IssueBookForm`) do not automatically push updates from other concurrent workstations without reopening or refreshing.
