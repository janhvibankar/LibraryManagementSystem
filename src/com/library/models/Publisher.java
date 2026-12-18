// Publisher.java
package com.library.models;

public class Publisher {
    private int publisherId;
    private String name;
    private String address;
    private String phoneNumber;

    // Constructor for fetching from DB
    public Publisher(int publisherId, String name, String address, String phoneNumber) {
        this.publisherId = publisherId;
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    // Constructor for adding a new Publisher (ID is auto-generated)
    public Publisher(String name, String address, String phoneNumber) {
        this.name = name;
        this.address = address;
        this.phoneNumber = phoneNumber;
    }

    // Getters and Setters (implement fully, similar to Author class)
    public int getPublisherId() { return publisherId; }
    public void setPublisherId(int publisherId) { this.publisherId = publisherId; }
    // ... (other getters/setters for name, address, phone)

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}