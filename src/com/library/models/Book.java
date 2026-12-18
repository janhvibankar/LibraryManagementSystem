// Book.java
package com.library.models; // <--- MUST MATCH YOUR PACKAGE NAME EXACTLY

public class Book {
    private int bookId;
    private String bookName;
    private int categoryId;
    private int authorId;
    private int publisherId;
    private String contents;
    private int noOfPages;
    private String edition;
    private String isbn;
    private int quantity;
    private int availableCopies;

    // ----------------------------------------------------
    // CONSTRUCTOR for fetching an existing Book from the DB
    // ----------------------------------------------------
    public Book(int bookId, String bookName, int categoryId, int authorId, int publisherId,
                String contents, int noOfPages, String edition, String isbn, int quantity, int availableCopies) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.categoryId = categoryId;
        this.authorId = authorId;
        this.publisherId = publisherId;
        this.contents = contents;
        this.noOfPages = noOfPages;
        this.edition = edition;
        this.isbn = isbn;
        this.quantity = quantity;
        this.availableCopies = availableCopies;
    }

    // ----------------------------------------------------
    // CONSTRUCTOR for creating a NEW Book (ID is auto-generated)
    // ----------------------------------------------------
    public Book(String bookName, int categoryId, int authorId, int publisherId,
                String contents, int noOfPages, String edition, String isbn, int quantity) {
        this.bookName = bookName;
        this.categoryId = categoryId;
        this.authorId = authorId;
        this.publisherId = publisherId;
        this.contents = contents;
        this.noOfPages = noOfPages;
        this.edition = edition;
        this.isbn = isbn;
        this.quantity = quantity;
        this.availableCopies = quantity; // Available copies equals initial quantity
    }

    // ----------------------------------------------------
    // GETTERS and SETTERS
    // ----------------------------------------------------

    // ID Getters/Setters
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    // Core Data Getters/Setters
    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }

    public String getContents() { return contents; }
    public void setContents(String contents) { this.contents = contents; }

    public int getNoOfPages() { return noOfPages; }
    public void setNoOfPages(int noOfPages) { this.noOfPages = noOfPages; }

    public String getEdition() { return edition; }
    public void setEdition(String edition) { this.edition = edition; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    // Quantity/Inventory Getters/Setters
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    // Foreign Key Getters/Setters
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }

    public int getPublisherId() { return publisherId; }
    public void setPublisherId(int publisherId) { this.publisherId = publisherId; }
}