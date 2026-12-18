package com.grocery.db;

import com.grocery.models.User;
import com.grocery.utils.PasswordUtil;

import java.sql.*;

public class UserDAO {

    public int createManager(String name, String email, String password) throws SQLException {
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO users (name, email, password_hash, role) "
                                + "VALUES (?, ?, ?, 'MANAGER') RETURNING user_id")) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Returns the manager if credentials match, otherwise null
    public User authenticateManager(String email, String password) throws SQLException {
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT user_id, name, email, password_hash FROM users "
                                + "WHERE email = ? AND role = 'MANAGER'")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                String hash = rs.getString("password_hash");
                if (!PasswordUtil.verify(password, hash))
                    return null;
                return new User(rs.getInt("user_id"), rs.getString("name"),
                        rs.getString("email"), hash);
            }
        }
    }
}