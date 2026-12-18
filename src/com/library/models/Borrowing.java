// Borrowing.java
package com.library.models; // <--- THIS LINE MUST BE EXACTLY CORRECT

import java.time.LocalDate;

public class Borrowing {
    private int borrowId;
    private int bookId;
    private int memberId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // Null if not returned

    // Constructor for fetching from DB
    public Borrowing(int borrowId, int bookId, int memberId, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate) {
        this.borrowId = borrowId;
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    // Constructor for creating a new loan
    public Borrowing(int bookId, int memberId, LocalDate borrowDate, LocalDate dueDate) {
        this(0, bookId, memberId, borrowDate, dueDate, null);
    }

    // --- Getters and Setters ---
    public int getBorrowId() { return borrowId; }
    public void setBorrowId(int borrowId) { this.borrowId = borrowId; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
}