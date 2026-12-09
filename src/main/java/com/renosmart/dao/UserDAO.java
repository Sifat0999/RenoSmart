package com.renosmart.dao;

import com.renosmart.model.Contractor;
import com.renosmart.model.Homeowner;
import com.renosmart.model.User;
import com.renosmart.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public User authenticate(String email, String password, String expectedRole) throws SQLException {
        String sql = "SELECT user_id, full_name, email, password_hash, role FROM users " +
                "WHERE email = ? AND password_hash = ? AND role = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email.trim());
            stmt.setString(2, password);
            stmt.setString(3, expectedRole.toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("user_id");
                    String fullName = rs.getString("full_name");
                    String userEmail = rs.getString("email");
                    String hash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    if ("CONTRACTOR".equalsIgnoreCase(role)) {
                        return new Contractor(id, fullName, userEmail, hash);
                    }
                    return new Homeowner(id, fullName, userEmail, hash);
                }
            }
        }
        return null;
    }
}