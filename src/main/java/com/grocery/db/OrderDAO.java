package com.grocery.db;

import java.math.BigDecimal;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.List;

public class OrderDAO {

    // items: productId -> quantity. Returns the new order ID.
    // Throws IllegalStateException if a product doesn't exist or stock is
    // insufficient.
    public int placeOrder(int customerId, Map<Integer, Integer> items, String paymentMethod) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order has no items");
        }
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            paymentMethod = "Cash";
        }
        boolean onCredit = paymentMethod.equalsIgnoreCase("Credit");

        // TreeMap sorts by product ID so concurrent orders lock rows in the same order
        // (avoids deadlocks)
        Map<Integer, Integer> sorted = new TreeMap<>(items);

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                Map<Integer, BigDecimal> prices = new HashMap<>();

                for (Map.Entry<Integer, Integer> e : sorted.entrySet()) {
                    int productId = e.getKey();
                    int qty = e.getValue();
                    if (qty <= 0) {
                        throw new IllegalArgumentException("Quantity must be positive for product " + productId);
                    }

                    // Atomic stock check + deduction
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE inventory SET current_stock = current_stock - ? "
                                    + "WHERE product_id = ? AND current_stock >= ?")) {
                        ps.setInt(1, qty);
                        ps.setInt(2, productId);
                        ps.setInt(3, qty);
                        if (ps.executeUpdate() == 0) {
                            throw new IllegalStateException(
                                    "Product " + productId + " not found or insufficient stock");
                        }
                    }

                    try (PreparedStatement ps = conn.prepareStatement(
                            "SELECT price FROM products WHERE product_id = ?")) {
                        ps.setInt(1, productId);
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            BigDecimal price = rs.getBigDecimal(1);
                            prices.put(productId, price);
                            total = total.add(price.multiply(BigDecimal.valueOf(qty)));
                        }
                    }
                }

                int orderId = insertReturningId(conn,
                        "INSERT INTO orders (customer_id, status) VALUES (?, ?) RETURNING order_id",
                        customerId, onCredit ? "Unpaid" : "Paid");

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)")) {
                    for (Map.Entry<Integer, Integer> e : sorted.entrySet()) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, e.getKey());
                        ps.setInt(3, e.getValue());
                        ps.setBigDecimal(4, prices.get(e.getKey()));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                int invoiceId = insertReturningId(conn,
                        "INSERT INTO invoices (order_id, total_amount) VALUES (?, ?) RETURNING invoice_id",
                        orderId, total);

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO delivery_notes (order_id, address) "
                                + "SELECT ?, address FROM customers WHERE customer_id = ?")) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, customerId);
                    ps.executeUpdate();
                }

                if (onCredit) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO accounts_receivable (invoice_id, amount_due, due_date) "
                                    + "VALUES (?, ?, CURRENT_DATE + 30)")) {
                        ps.setInt(1, invoiceId);
                        ps.setBigDecimal(2, total);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO receipts (order_id, payment_method, total_amount) VALUES (?, ?, ?)")) {
                        ps.setInt(1, orderId);
                        ps.setString(2, paymentMethod);
                        ps.setBigDecimal(3, total);
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                return orderId;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // customerId = null returns every order (manager view)
    public List<Map<String, Object>> listOrders(Integer customerId) throws SQLException {
        String base = "SELECT o.order_id, o.customer_id, u.name AS customer_name, o.order_date, "
                + "o.status, i.total_amount "
                + "FROM orders o JOIN users u ON u.user_id = o.customer_id "
                + "JOIN invoices i ON i.order_id = o.order_id ";
        if (customerId == null) {
            return Database.queryMaps(base + "ORDER BY o.order_date DESC");
        }
        return Database.queryMaps(base + "WHERE o.customer_id = ? ORDER BY o.order_date DESC", customerId);
    }

    // Marks a credit invoice as paid: receivable closed, order set to Paid, receipt
    // created. One transaction.
    public boolean payReceivable(int arId, String paymentMethod) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int invoiceId;
                BigDecimal amount;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE accounts_receivable SET is_paid = TRUE "
                                + "WHERE ar_id = ? AND NOT is_paid RETURNING invoice_id, amount_due")) {
                    ps.setInt(1, arId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false; // not found or already paid
                        }
                        invoiceId = rs.getInt(1);
                        amount = rs.getBigDecimal(2);
                    }
                }
                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE orders SET status = 'Paid' "
                                + "WHERE order_id = (SELECT order_id FROM invoices WHERE invoice_id = ?) "
                                + "RETURNING order_id")) {
                    ps.setInt(1, invoiceId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        orderId = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO receipts (order_id, payment_method, total_amount) VALUES (?, ?, ?)")) {
                    ps.setInt(1, orderId);
                    ps.setString(2, paymentMethod);
                    ps.setBigDecimal(3, amount);
                    ps.executeUpdate();
                }
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private int insertReturningId(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}