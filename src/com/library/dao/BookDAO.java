package com.library.dao;

import com.library.DBConnection;
import com.library.models.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    public boolean addBook(Book book) {
        String sql = "INSERT INTO Books (book_name, category_id, author_id, publisher_id, contents, no_of_pages, edition, isbn, quantity, available_copies) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, book.getBookName());
            pstmt.setInt(2, book.getCategoryId());
            pstmt.setInt(3, book.getAuthorId());
            pstmt.setInt(4, book.getPublisherId());
            pstmt.setString(5, book.getContents());
            pstmt.setInt(6, book.getNoOfPages());
            pstmt.setString(7, book.getEdition());
            pstmt.setString(8, book.getIsbn());
            pstmt.setInt(9, book.getQuantity());
            pstmt.setInt(10, book.getAvailableCopies());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        book.setBookId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
        }
        return false;
    }

    public List<Object[]> getAllBooksWithNames() {
        List<Object[]> books = new ArrayList<>();
        String sql = "SELECT b.book_id, b.book_name, c.category_name, a.name AS author_name, p.name AS publisher_name, " +
                "b.contents, b.no_of_pages, b.edition, b.isbn, b.quantity, b.available_copies, " +
                "b.category_id, b.author_id, b.publisher_id " +
                "FROM Books b " +
                "JOIN Categories c ON b.category_id = c.category_id " +
                "JOIN Authors a ON b.author_id = a.author_id " +
                "JOIN Publishers p ON b.publisher_id = p.publisher_id";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getString("category_name"),
                        rs.getString("author_name"),
                        rs.getString("publisher_name"),
                        rs.getString("contents"),
                        rs.getInt("no_of_pages"),
                        rs.getString("edition"),
                        rs.getString("isbn"),
                        rs.getInt("quantity"),
                        rs.getInt("available_copies"),
                        rs.getInt("category_id"),
                        rs.getInt("author_id"),
                        rs.getInt("publisher_id")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all books: " + e.getMessage());
        }
        return books;
    }

    public boolean updateBook(Book book) {
        String sql = "UPDATE Books SET book_name=?, category_id=?, author_id=?, publisher_id=?, contents=?, no_of_pages=?, edition=?, isbn=?, quantity=?, available_copies=? WHERE book_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getBookName());
            pstmt.setInt(2, book.getCategoryId());
            pstmt.setInt(3, book.getAuthorId());
            pstmt.setInt(4, book.getPublisherId());
            pstmt.setString(5, book.getContents());
            pstmt.setInt(6, book.getNoOfPages());
            pstmt.setString(7, book.getEdition());
            pstmt.setString(8, book.getIsbn());
            pstmt.setInt(9, book.getQuantity());
            pstmt.setInt(10, book.getAvailableCopies());
            pstmt.setInt(11, book.getBookId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteBook(int bookId) {
        String sql = "DELETE FROM Books WHERE book_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Updates available_copies within an existing transaction connection while enforcing
     * inventory bounds (0 &lt;= available_copies &lt;= quantity).
     */
    public boolean updateAvailableCopies(Connection conn, int bookId, int change) throws SQLException {
        if (change == 0) {
            return true;
        }

        String sql = change < 0
                ? "UPDATE Books SET available_copies = available_copies + ? WHERE book_id = ? AND available_copies + ? >= 0"
                : "UPDATE Books SET available_copies = available_copies + ? WHERE book_id = ? AND available_copies + ? <= quantity";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, change);
            pstmt.setInt(2, bookId);
            pstmt.setInt(3, change);
            return pstmt.executeUpdate() > 0;
        }
    }
}
