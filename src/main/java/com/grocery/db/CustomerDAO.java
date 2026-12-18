package com.grocery.db;

import com.grocery.models.Customer;
import com.grocery.utils.PasswordUtil;

import java.sql.*;

public class CustomerDAO {

    // Creates the users row and the customers row in one transaction.
    // A duplicate email throws an SQLException (SQLState 23505).
    public Customer register(String name, String email, String password, String address) throws SQLException {
        String hash = PasswordUtil.hash(password);
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO users (name, email, password_hash, role) "
                                + "VALUES (?, ?, ?, 'CUSTOMER') RETURNING user_id")) {
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, hash);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO customers (customer_id, address) VALUES (?, ?)")) {
                    ps.setInt(1, id);
                    ps.setString(2, address);
                    ps.executeUpdate();
                }
                conn.commit();
                return new Customer(id, name, email, hash, id, address);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Returns the customer if email + password match, otherwise null
    public Customer authenticate(String email, String password) throws SQLException {
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "SELECT u.user_id, u.name, u.email, u.password_hash, c.address "
                                + "FROM users u JOIN customers c ON c.customer_id = u.user_id "
                                + "WHERE u.email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;
                String hash = rs.getString("password_hash");
                if (!PasswordUtil.verify(password, hash))
                    return null;
                int id = rs.getInt("user_id");
                return new Customer(id, rs.getString("name"), rs.getString("email"),
                        hash, id, rs.getString("address"));
            }
        }
    }
}