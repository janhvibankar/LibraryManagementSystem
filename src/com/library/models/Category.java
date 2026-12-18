// Category.java
package com.library.models;

public class Category {
    private int categoryId;
    private String categoryName;
    private String status; // Active or Inactive

    // Constructor for fetching from DB
    public Category(int categoryId, String categoryName, String status) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.status = status;
    }

    // Constructor for adding a new Category (ID is auto-generated)
    public Category(String categoryName, String status) {
        this.categoryName = categoryName;
        this.status = status;
    }

    // --- Getters and Setters ---
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}