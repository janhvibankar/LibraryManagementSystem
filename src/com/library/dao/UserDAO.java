package com.library.dao;

import com.library.DBConnection;
import com.library.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    /**
     * Authenticates a user by username and password.
     * Supports PBKDF2-hashed passwords and transparently migrates legacy plaintext passwords on login.
     */
    public boolean authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return false;
        }

        String trimmedUser = username.trim();
        String sql = "SELECT password FROM Users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trimmedUser);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String storedPassword = rs.getString("password");
                boolean valid = PasswordUtil.verifyPassword(password, storedPassword);
                if (valid && !PasswordUtil.isHashed(storedPassword)) {
                    upgradePasswordHash(conn, trimmedUser, password);
                }
                return valid;
            }
        } catch (SQLException e) {
            System.err.println("Database error during login authentication: " + e.getMessage());
            return false;
        }
    }

    private void upgradePasswordHash(Connection conn, String username, String rawPassword) {
        String updateSql = "UPDATE Users SET password = ? WHERE username = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
            pstmt.setString(1, PasswordUtil.hashPassword(rawPassword));
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Warning: Failed to upgrade legacy password hash for user " + username + ": " + e.getMessage());
        }
    }
}
