package com.library.models;

public class Author {
    private int authorId;
    private String name;
    private String address;
    private String phoneNumber;

    // Constructor for fetching an existing Author from the DB
    public Author(int authorId, String name, String address, String phoneNumber) {
        this.authorId = authorId;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    // Constructor for adding a new Author (ID is auto-generated)
    public Author(String name, String address, String phoneNumber) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    // --- Getters and Setters ---

    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    @Override
    public String toString() {
        return name; // Useful for dropdowns later
    }
}