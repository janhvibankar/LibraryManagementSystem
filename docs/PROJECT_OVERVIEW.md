# Project Overview

## Introduction

The **Library Management System** is a Java Swing desktop application backed by a MySQL 8.0 relational database via JDBC (`mysql-connector-j-9.4.0.jar`). It enables library administrators to manage book inventory, reference entities (categories, authors, publishers), library members, and book borrowing/return transactions.

## Problem Statement

Managing a library catalog and circulation workflow manually leads to inventory mismatches, duplicate book records, lost loan tracking, and inconsistent late-fine calculations. A centralized relational database paired with a structured desktop interface ensures that book availability stays synchronized with active loans.

## Objectives

- Authenticate authorized library personnel before granting access to management screens.
- Maintain normalized records for categories, authors, publishers, books, and members.
- Track total stock (`quantity`) and real-time shelf availability (`available_copies`).
- Execute book issuing and returning inside atomic SQL transactions.
- Compute overdue days and late fees automatically during book returns.

## Scope

**Included in Current Implementation:**
- Staff login (`LoginForm`) verified against the `Users` table.
- Dashboard (`MainDashboardForm`) displaying live counts and daily activity metrics.
- Full CRUD workflows for Categories, Authors, Publishers, Members, and Books.
- Book issue workflow (`IssueBookForm`) with member lookup and active loans table.
- Book return workflow (`ReturnBookForm`) with overdue-day calculation and fine preview.

**Outside Current Scope:**
- Self-service patron portal or web/mobile frontend.
- Multi-role authorization (`Admin` vs. `Member` permissions).
- Fine persistence, payment receipts, and returned-loan history reporting.
- Full-text search and filtering across catalog tables.

## Features

1. **Authentication:** Username/password login with PBKDF2-HMAC-SHA256 verification and automatic migration of legacy plaintext passwords.
2. **Dashboard Overview:** Live cards for Total Books, Registered Members, and Books Issued, plus Today's Activity (issued today, returned today, overdue count, available stock).
3. **Master Data Management:** Separate Swing windows for Categories, Authors, Publishers, Members, and Books.
4. **Circulation Transactions:** Transactional `issueBook` and `returnBookTransaction` with inventory bounds enforcement.

## Technology Stack

- **Language:** Java SE (JDK 23)
- **GUI:** Java Swing (`javax.swing.*`) and AWT (`java.awt.*`)
- **Database:** MySQL 8.0 (`InnoDB`)
- **Driver:** MySQL Connector/J `9.4.0`
- **Tests:** Pure-Java unit and integration test runners (`tests/com/library/`)

## Project Limitations

- Direct JDBC desktop architecture requires database connectivity from the client machine.
- Single `Users` login flow without an in-app user registration or password-reset form.
- Calculated fines are displayed at return time (`$5.00/day`) but not stored in the database.
- CRUD tables do not include search/filter bars or CSV/PDF export.
