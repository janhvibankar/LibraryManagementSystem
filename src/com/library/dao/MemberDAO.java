package com.library.dao;

import com.library.DBConnection;
import com.library.models.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public boolean addMember(Member member) {
        String sql = "INSERT INTO Members (name, address, phone_number, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getAddress());
            pstmt.setString(3, member.getPhoneNumber());
            pstmt.setString(4, member.getEmail());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        member.setMemberId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding member: " + e.getMessage());
        }
        return false;
    }

    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM Members";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                members.add(new Member(
                        rs.getInt("member_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("phone_number"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all members: " + e.getMessage());
        }
        return members;
    }

    public boolean updateMember(Member member) {
        String sql = "UPDATE Members SET name = ?, address = ?, phone_number = ?, email = ? WHERE member_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getAddress());
            pstmt.setString(3, member.getPhoneNumber());
            pstmt.setString(4, member.getEmail());
            pstmt.setInt(5, member.getMemberId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error updating member: " + e.getMessage());
            return false;
        }
    }

    /**
     * Checks whether the member currently has any unreturned borrowed books.
     */
    public boolean hasActiveBorrowings(int memberId) {
        String sql = "SELECT COUNT(*) FROM Borrowings WHERE member_id = ? AND return_date IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking active borrowings for member: " + e.getMessage());
            return true; // Fail safe: block deletion if check fails
        }
    }

    /**
     * Deletes a member and their completed (returned) borrowing history in a transaction.
     * Refuses deletion if the member still has unreturned books so book inventory stays consistent.
     */
    public boolean deleteMember(int memberId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlCheckActive = "SELECT COUNT(*) FROM Borrowings WHERE member_id = ? AND return_date IS NULL FOR UPDATE";
            try (PreparedStatement pstmtCheck = conn.prepareStatement(sqlCheckActive)) {
                pstmtCheck.setInt(1, memberId);
                try (ResultSet rs = pstmtCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            String sqlDeleteReturnedBorrowings = "DELETE FROM Borrowings WHERE member_id = ? AND return_date IS NOT NULL";
            try (PreparedStatement pstmtBorrowings = conn.prepareStatement(sqlDeleteReturnedBorrowings)) {
                pstmtBorrowings.setInt(1, memberId);
                pstmtBorrowings.executeUpdate();
            }

            String sqlDeleteMember = "DELETE FROM Members WHERE member_id = ?";
            int affectedRows;
            try (PreparedStatement pstmtMember = conn.prepareStatement(sqlDeleteMember)) {
                pstmtMember.setInt(1, memberId);
                affectedRows = pstmtMember.executeUpdate();
            }

            if (affectedRows > 0) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error processing member deletion transaction: " + e.getMessage());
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
                    System.err.println("Error closing connection: " + e.getMessage());
                }
            }
        }
    }

    public Member getMemberById(int memberId) {
        String sql = "SELECT * FROM Members WHERE member_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Member(
                            rs.getInt("member_id"),
                            rs.getString("name"),
                            rs.getString("address"),
                            rs.getString("phone_number"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching member by ID: " + e.getMessage());
        }
        return null;
    }
}
