package com.library.dao;

import com.library.DBConnection;
import com.library.models.Borrowing;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BorrowingDAO {

    private final BookDAO bookDAO = new BookDAO();

    public boolean issueBook(Borrowing borrowing) {
        if (borrowing == null || borrowing.getBorrowDate() == null || borrowing.getDueDate() == null
                || borrowing.getDueDate().isBefore(borrowing.getBorrowDate())) {
            return false;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlInsert = "INSERT INTO Borrowings (book_id, member_id, borrow_date, due_date) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, borrowing.getBookId());
                pstmt.setInt(2, borrowing.getMemberId());
                pstmt.setDate(3, Date.valueOf(borrowing.getBorrowDate()));
                pstmt.setDate(4, Date.valueOf(borrowing.getDueDate()));

                if (pstmt.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        borrowing.setBorrowId(generatedKeys.getInt(1));
                    }
                }
            }

            if (!bookDAO.updateAvailableCopies(conn, borrowing.getBookId(), -1)) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction failed (issueBook): " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection after transaction: " + e.getMessage());
                }
            }
        }
    }

    public List<Object[]> getAllIssuedBooks() {
        List<Object[]> issuesList = new ArrayList<>();
        String sql = "SELECT b.borrow_id, m.member_id, m.name, bk.book_name, b.borrow_date, b.due_date " +
                "FROM Borrowings b " +
                "JOIN Members m ON b.member_id = m.member_id " +
                "JOIN Books bk ON b.book_id = bk.book_id " +
                "WHERE b.return_date IS NULL";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                issuesList.add(new Object[]{
                        rs.getInt("borrow_id"),
                        rs.getInt("member_id"),
                        rs.getString("name"),
                        rs.getString("book_name"),
                        rs.getDate("borrow_date").toString(),
                        rs.getDate("due_date").toString()
                });
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all issued books: " + e.getMessage());
        }
        return issuesList;
    }

    public List<Object[]> getBorrowedBooksByMemberId(int memberId) {
        List<Object[]> borrowedList = new ArrayList<>();
        String sql = "SELECT b.borrow_id, m.name, bk.book_name, b.borrow_date, b.due_date, bk.book_id " +
                "FROM Borrowings b " +
                "JOIN Members m ON b.member_id = m.member_id " +
                "JOIN Books bk ON b.book_id = bk.book_id " +
                "WHERE b.member_id = ? AND b.return_date IS NULL";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    borrowedList.add(new Object[]{
                            rs.getInt("borrow_id"),
                            rs.getString("book_name"),
                            rs.getDate("borrow_date").toLocalDate(),
                            rs.getDate("due_date").toLocalDate(),
                            rs.getInt("book_id")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching borrowed books by member: " + e.getMessage());
        }
        return borrowedList;
    }

    public boolean returnBookTransaction(int borrowId, int bookId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlUpdateBorrowing = "UPDATE Borrowings SET return_date = ? WHERE borrow_id = ? AND return_date IS NULL";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateBorrowing)) {
                pstmt.setDate(1, Date.valueOf(LocalDate.now()));
                pstmt.setInt(2, borrowId);

                if (pstmt.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            if (!bookDAO.updateAvailableCopies(conn, bookId, 1)) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction failed (returnBookTransaction): " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Error closing connection after transaction: " + e.getMessage());
                }
            }
        }
    }
}
