package com.grocery.db;

import com.grocery.models.Product;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String SELECT_BASE =
            "SELECT p.product_id, p.name, p.price, p.category, COALESCE(i.current_stock, 0) AS stock "
          + "FROM products p LEFT JOIN inventory i ON i.product_id = p.product_id ";

    // Inserts the product AND its inventory row in one transaction. Returns the new product ID.
    public int insert(Product p) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO products (name, price, category) VALUES (?, ?, ?) RETURNING product_id")) {
                    ps.setString(1, p.getName());
                    ps.setBigDecimal(2, BigDecimal.valueOf(p.getPrice()));
                    ps.setString(3, p.getCategory());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        newId = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO inventory (product_id, current_stock) VALUES (?, ?)")) {
                    ps.setInt(1, newId);
                    ps.setInt(2, p.getQuantity());
                    ps.executeUpdate();
                }
                conn.commit();
                return newId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "ORDER BY p.product_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Product findById(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "WHERE p.product_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // Updates name, price, category and stock
    public boolean update(Product p) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int rows;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE products SET name = ?, price = ?, category = ? WHERE product_id = ?")) {
                    ps.setString(1, p.getName());
                    ps.setBigDecimal(2, BigDecimal.valueOf(p.getPrice()));
                    ps.setString(3, p.getCategory());
                    ps.setInt(4, p.getProductId());
                    rows = ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE inventory SET current_stock = ? WHERE product_id = ?")) {
                    ps.setInt(1, p.getQuantity());
                    ps.setInt(2, p.getProductId());
                    ps.executeUpdate();
                }
                conn.commit();
                return rows > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Fails with an SQLException if the product appears in any order (foreign key protects order history)
    public boolean delete(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("product_id"),
                rs.getString("name"),
                rs.getBigDecimal("price").doubleValue(),
                rs.getInt("stock"),
                rs.getString("category"));
    }
}
