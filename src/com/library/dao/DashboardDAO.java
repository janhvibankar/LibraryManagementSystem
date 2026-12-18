package com.library.dao;

import com.library.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DashboardDAO {

    private int getCount(String sqlQuery) {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlQuery)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching dashboard count: " + e.getMessage());
        }
        return 0;
    }

    public int getTotalBooks() {
        return getCount("SELECT COALESCE(SUM(quantity), 0) FROM Books");
    }

    public int getAvailableBooks() {
        return getCount("SELECT COALESCE(SUM(available_copies), 0) FROM Books");
    }

    public int getTotalMembers() {
        return getCount("SELECT COUNT(*) FROM Members");
    }

    public int getTotalIssuedBooks() {
        return getCount("SELECT COUNT(*) FROM Borrowings WHERE return_date IS NULL");
    }

    public int getBooksIssuedToday() {
        return getCount("SELECT COUNT(*) FROM Borrowings WHERE borrow_date = CURRENT_DATE");
    }

    public int getBooksReturnedToday() {
        return getCount("SELECT COUNT(*) FROM Borrowings WHERE return_date = CURRENT_DATE");
    }

    public int getOverdueBooksCount() {
        return getCount("SELECT COUNT(*) FROM Borrowings WHERE return_date IS NULL AND due_date < CURRENT_DATE");
    }
}
