# User Guide

## 1. Launching the Application

1. Ensure MySQL (`MySQL80`) is running, `library_db` is initialized, and `.env` (or `DB_USER`/`DB_PASSWORD` env vars) is configured.
2. Run from PowerShell:
   ```powershell
   java -cp "out;lib\mysql-connector-j-9.4.0.jar" com.library.gui.LoginForm
   ```
3. On the **Library Login** window, enter your username and password (for local seed data: `admin` / `admin123`) and click **LOGIN** (or press `Enter`).

## 2. Navigating the Dashboard

After login, `MainDashboardForm` opens with three tabs and a top menu bar:
- **File Menu:** `Refresh Dashboard` reloads all statistics; `Logout` returns to `LoginForm`.
- **Dashboard Tab:** Displays live metrics (*Total Books*, *Registered Members*, *Books Issued*), *Quick Actions* (*Issue New Book*, *Return Book*, *Refresh Stats*), and *Today's Activity*.
- **Master Data Management Tab:** Buttons to open *Category*, *Author*, *Publisher*, *Member*, and *Book* management windows.
- **Borrowing & Returns Tab:** Buttons to open *Issue Book* and *Return Book* windows.

## 3. Using Master Data Forms

All five master data forms (*Category*, *Author*, *Publisher*, *Member*, *Book*) follow the same workflow:
- **Add:** Fill in the left-side fields and click **Add**. Required fields are validated automatically.
- **Update:** Click any row in the right-side table to populate the form, edit the fields, and click **Update**.
- **Delete:** Select a row in the table, click **Delete**, and confirm. Records linked by foreign keys (e.g., an Author with Books, or a Member with unreturned loans) cannot be deleted until dependencies are resolved.
- **Clear:** Resets all form fields and clears the table selection.

> **Tip:** Set up at least one **Category**, **Author**, and **Publisher** before adding a **Book**, because the Book form loads them into its dropdown menus.

## 4. Issuing a Book (`Issue Book`)

1. Open **Issue Book** (from *Quick Actions* or *Borrowing & Returns*).
2. Type a valid numeric **Member ID** and press `Enter` (or click away). The **Member Name** populates automatically.
3. Choose an available book from the **Book** dropdown (only books with `available_copies > 0` are listed).
4. Review or adjust **Issue Date** and **Due Date** (`YYYY-MM-DD`, defaults to today and +14 days).
5. Click **Issue Book**. The active issues table updates and available stock decreases by 1.

## 5. Returning a Book (`Return Book`)

1. Open **Return Book**.
2. Enter the **Member ID** and press `Enter` (or click away). All currently unreturned books for that member load in the right-side table.
3. Click a borrowed book row to inspect **Days Overdue** and **Total Fine ($)** (computed at `$5.00` per day past `due_date`).
4. Click **Return Book** and confirm. The return date is recorded, stock increases by 1, and the table refreshes with any remaining active loans for that member.

## 6. User Roles

All authenticated accounts in `Users` currently share the same full administrative interface.

## 7. Common Problems and Solutions

- **"Invalid Username or Password"**: Confirm `library_db` is seeded (`database/sample_data.sql`) and `.env` points to `library_db`.
- **"Member ID not found"**: Check the numeric ID in **Member Management** (`MemberForm`).
- **Book dropdown is empty in `Issue Book`**: Either no books exist yet, or all copies currently have `available_copies = 0`.
- **Cannot delete a Member**: The member still has at least one unreturned book; return all active loans for that member first.
