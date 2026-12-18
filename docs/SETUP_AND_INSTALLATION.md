# Setup and Installation Guide

## System Requirements

- **Operating System:** Windows 10/11 (instructions below use PowerShell), macOS, or Linux with GUI support.
- **CPU / RAM:** Standard workstation capable of running JVM + MySQL 8.0 (minimum 2 GB free RAM recommended).

## Software Prerequisites

| Software | Verified Local Version | Notes |
|---|---|---|
| Java Development Kit (JDK) | Oracle JDK `23.0.1` | Compatible with JDK 17+ (`javac` & `java` required) |
| MySQL Server & Client | MySQL Community Server `8.0.46` | Service `MySQL80` must be running |
| MySQL Connector/J | `9.4.0` | Bundled at `lib/mysql-connector-j-9.4.0.jar` |
| IDE (Optional) | IntelliJ IDEA | Project also builds directly via `javac` |

## Installation

1. Extract or clone the repository into a local directory (e.g., `D:\projects\LibraryManagementSystem`).
2. Confirm `javac` and `mysql` are available:
   ```powershell
   javac -version
   mysql --version
   ```
   *(If `java` on `PATH` points to an Oracle `javapath` shim that behaves unexpectedly, invoke `C:\Program Files\Java\jdk-23\bin\javac.exe` and `java.exe` directly or place `%JAVA_HOME%\bin` first in `PATH`.)*

## Database Initialization

1. Confirm the `MySQL80` Windows service is running:
   ```powershell
   Get-Service MySQL80
   ```
2. Initialize the database schema and sample data:
   ```powershell
   mysql -u root -p -e "SOURCE database/schema.sql; SOURCE database/sample_data.sql;"
   ```
3. *(Recommended)* Create a dedicated database user instead of using `root`:
   ```sql
   CREATE USER IF NOT EXISTS 'library_user'@'localhost' IDENTIFIED BY '<your_strong_password>';
   GRANT SELECT, INSERT, UPDATE, DELETE ON library_db.* TO 'library_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

## Configuration

1. Copy `.env.example` to `.env` in the repository root:
   ```powershell
   Copy-Item .env.example .env
   ```
2. Update `.env` with your local credentials:
   ```env
   DB_URL=jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   DB_USER=library_user
   DB_PASSWORD=<your_strong_password>
   ```
   Alternatively, export `DB_URL`, `DB_USER`, and `DB_PASSWORD` as OS environment variables or pass `-Ddb.user=... -Ddb.password=...` to `java`.

## Local Execution

Compile and run from PowerShell:
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$src = Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName }
javac -cp "lib\mysql-connector-j-9.4.0.jar" -d out $src
java -cp "out;lib\mysql-connector-j-9.4.0.jar" com.library.DBConnection
java -cp "out;lib\mysql-connector-j-9.4.0.jar" com.library.gui.LoginForm
```

## Common Setup Errors and Solutions

| Error | Cause | Solution |
|---|---|---|
| `Database credentials are not configured` | Missing `.env` / `DB_USER` / `DB_PASSWORD` | Copy `.env.example` to `.env` and set `DB_USER` and `DB_PASSWORD` |
| `Access denied for user ...` | Wrong MySQL username/password or user not created | Verify credentials in `.env` and grant privileges on `library_db.*` |
| `Unknown database 'library_db'` | Schema script was not executed | Run `database/schema.sql` against MySQL |
| `Public Key Retrieval is not allowed` | MySQL 8 `caching_sha2_password` over non-TLS localhost | Include `allowPublicKeyRetrieval=true` in `DB_URL` (present in default URL and `.env.example`) |
| `Communications link failure` | `MySQL80` service is stopped or wrong host/port | Start `MySQL80` service and confirm MySQL listens on `localhost:3306` |
