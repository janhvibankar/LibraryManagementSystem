// PublisherDAO.java
package com.library.dao;

import com.library.DBConnection;
import com.library.models.Publisher;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PublisherDAO {

    // --- C: Create (Add New Publisher) ---
    public boolean addPublisher(Publisher publisher) {
        String sql = "INSERT INTO Publishers (name, address, phone_number) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Set parameters 1, 2, 3
            pstmt.setString(1, publisher.getName());
            pstmt.setString(2, publisher.getAddress());
            pstmt.setString(3, publisher.getPhoneNumber());

            int affectedRows = pstmt.executeUpdate();
            // Handle generated keys and return success/failure
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        publisher.setPublisherId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding publisher: " + e.getMessage());
        }
        return false;
    }

    // --- R: Read (Get All Publishers) ---
    public List<Publisher> getAllPublishers() {
        List<Publisher> publishers = new ArrayList<>();
        String sql = "SELECT * FROM Publishers";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                publishers.add(new Publisher(
                        rs.getInt("publisher_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("phone_number")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all publishers: " + e.getMessage());
        }
        return publishers;
    }

    // --- U: Update (Edit Publisher Details) ---
    // --- D: Delete (Remove Publisher) ---
    // Implement these two methods using the pattern from AuthorDAO.java

    public boolean updatePublisher(Publisher publisher) {
        String sql = "UPDATE Publishers SET name = ?, address = ?, phone_number = ? WHERE publisher_id = ?";
        // Implementation similar to AuthorDAO.updateAuthor...
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, publisher.getName());
            pstmt.setString(2, publisher.getAddress());
            pstmt.setString(3, publisher.getPhoneNumber());
            pstmt.setInt(4, publisher.getPublisherId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating publisher: " + e.getMessage());
            return false;
        }
    }

    public boolean deletePublisher(int publisherId) {
        String sql = "DELETE FROM Publishers WHERE publisher_id = ?";
        // Implementation similar to AuthorDAO.deleteAuthor...
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, publisherId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting publisher: " + e.getMessage());
            return false;
        }
    }
}