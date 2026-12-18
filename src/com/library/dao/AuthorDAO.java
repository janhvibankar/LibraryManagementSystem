package com.library.dao;

import com.library.DBConnection;
import com.library.models.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorDAO {

    // --- C: Create (Add New Author) ---
    public boolean addAuthor(Author author) {
        String sql = "INSERT INTO Authors (name, address, phone_number) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, author.getName());
            pstmt.setString(2, author.getAddress());
            pstmt.setString(3, author.getPhoneNumber());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Retrieve the auto-generated ID
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        author.setAuthorId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding author: " + e.getMessage());
        }
        return false;
    }

    // --- R: Read (Get All Authors) ---
    public List<Author> getAllAuthors() {
        List<Author> authors = new ArrayList<>();
        String sql = "SELECT * FROM Authors";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                authors.add(new Author(
                        rs.getInt("author_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("phone_number")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all authors: " + e.getMessage());
        }
        return authors;
    }

    // --- U: Update (Edit Author Details) ---
    public boolean updateAuthor(Author author) {
        String sql = "UPDATE Authors SET name = ?, address = ?, phone_number = ? WHERE author_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, author.getName());
            pstmt.setString(2, author.getAddress());
            pstmt.setString(3, author.getPhoneNumber());
            pstmt.setInt(4, author.getAuthorId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error updating author: " + e.getMessage());
        }
        return false;
    }

    // --- D: Delete (Remove Author) ---
    public boolean deleteAuthor(int authorId) {
        String sql = "DELETE FROM Authors WHERE author_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, authorId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting author: " + e.getMessage());
        }
        return false;
    }
}