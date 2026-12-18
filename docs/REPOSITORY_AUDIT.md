# Repository Audit

## 1. Original Repository Structure

Before cleanup, the extracted ZIP archive contained:
- `src/Main.java` — default IntelliJ JDK 25 `"Hello and welcome!"` template (unused).
- `src/DBConnection.java` — declared `package com.library;` while sitting at the `src/` root, with hardcoded MySQL `root` credentials.
- `src/resources/library_bg.png.jpg` — unreferenced image file with double extension.
- `src/com/library/{dao,gui,models}/...` — core Java source files.
- `lib/mysql-connector-j-9.4.0.jar` — MySQL JDBC driver.
- `out/` — precompiled `.class` build artifacts checked into the archive.
- `.idea/workspace.xml` — local developer IDE session file containing personal machine paths, run configurations, and breakpoints.
- `.gitignore`, `.idea/misc.xml`, `.idea/modules.xml`, `.idea/.gitignore`, `LibraryManagementSystem.iml`.
- **Missing:** No `README.md`, no `.sql` schema or seed scripts, no `.env.example`, no `tests/`, and no `docs/`.

## 2. Cleanup Performed

### Files Removed and Reasons
| Removed Path | Reason |
|---|---|
| `src/Main.java` | Unused IntelliJ template (`void main()` / `IO.println`); failed compilation on JDK 23 and was never part of the LMS application. |
| `src/DBConnection.java` | Relocated to `src/com/library/DBConnection.java` to match its `package com.library;` declaration and refactored to remove hardcoded credentials. |
| `out/` | Compiled `.class` build artifacts; regenerated on build and excluded via `.gitignore`. |
| `.idea/workspace.xml` | Developer-specific IDE session/breakpoint file containing absolute paths from the original machine; already listed in `.idea/.gitignore`. |
| `src/resources/` | Moved `library_bg.png.jpg` into top-level `resources/` and removed empty `src/resources/`. |

### Files Retained
- All domain models (`src/com/library/models/*.java`).
- All DAOs (`src/com/library/dao/*.java`) — preserved and bug-fixed.
- All Swing forms and custom prompt components (`src/com/library/gui/**/*.java`) — preserved and bug-fixed.
- JDBC driver (`lib/mysql-connector-j-9.4.0.jar`).
- Original image asset (`resources/library_bg.png.jpg`).
- Updated IntelliJ project metadata (`LibraryManagementSystem.iml`, `.idea/misc.xml`, `.idea/modules.xml`, `.idea/.gitignore`).

### Files Added
- `database/schema.sql`, `database/sample_data.sql`, `database/setup_user.sql`, `database/README.md`
- `src/com/library/util/PasswordUtil.java`, `src/com/library/util/ValidationUtil.java`
- `src/com/library/gui/components/ComboItem.java`, `src/com/library/gui/components/NonEditableTableModel.java`
- `tests/com/library/UnitTestRunner.java`, `tests/com/library/DatabaseIntegrationTest.java`
- `.env.example`, `README.md`, `DEPLOYMENT.md`, and `docs/*.md`

## 3. Dependency Audit

| Dependency | Location | Version | Purpose | Status |
|---|---|---|---|---|
| MySQL Connector/J | `lib/mysql-connector-j-9.4.0.jar` | `9.4.0` | JDBC driver for MySQL 8.0 | Required, retained as-is |
| Java Standard Library | JDK 23 | `23.0.1` | Swing GUI, JDBC API, `javax.crypto` PBKDF2 | Built-in |

No unnecessary external dependencies were added.

## 4. Final Repository Structure

See [README.md](../README.md#10-complete-project-folder-structure) for the complete annotated directory tree.
