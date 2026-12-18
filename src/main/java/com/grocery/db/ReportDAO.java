package com.grocery.db;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    // Headline numbers for the dashboard cards
    public Map<String, Object> summary() throws SQLException {
        Map<String, Object> out = new LinkedHashMap<>();
        out.putAll(Database.queryMaps(
                "SELECT COALESCE(SUM(i.total_amount), 0) AS total_sales, COUNT(*) AS order_count "
                        + "FROM invoices i JOIN orders o ON o.order_id = i.order_id "
                        + "WHERE o.status <> 'Cancelled'")
                .get(0));
        out.put("outstanding_receivables", Database.queryMaps(
                "SELECT COALESCE(SUM(amount_due), 0) AS v FROM accounts_receivable WHERE NOT is_paid")
                .get(0).get("v"));
        out.put("low_stock_count", Database.queryMaps(
                "SELECT COUNT(*) AS v FROM inventory WHERE current_stock <= reorder_level")
                .get(0).get("v"));
        return out;
    }

    // Revenue per day for the last N days (feeds the sales chart)
    public List<Map<String, Object>> salesByDay(int days) throws SQLException {
        return Database.queryMaps(
                "SELECT o.order_date::date AS day, SUM(i.total_amount) AS revenue, COUNT(*) AS orders "
                        + "FROM orders o JOIN invoices i ON i.order_id = o.order_id "
                        + "WHERE o.status <> 'Cancelled' AND o.order_date >= CURRENT_DATE - ?::int "
                        + "GROUP BY o.order_date::date ORDER BY day",
                days);
    }

    public List<Map<String, Object>> topProducts(int limit) throws SQLException {
        return Database.queryMaps(
                "SELECT p.product_id, p.name, SUM(oi.quantity) AS units_sold, "
                        + "SUM(oi.quantity * oi.unit_price) AS revenue "
                        + "FROM order_items oi JOIN products p ON p.product_id = oi.product_id "
                        + "JOIN orders o ON o.order_id = oi.order_id "
                        + "WHERE o.status <> 'Cancelled' "
                        + "GROUP BY p.product_id, p.name ORDER BY revenue DESC LIMIT ?",
                limit);
    }

    public List<Map<String, Object>> lowStock() throws SQLException {
        return Database.queryMaps(
                "SELECT p.product_id, p.name, i.current_stock, i.reorder_level "
                        + "FROM inventory i JOIN products p ON p.product_id = i.product_id "
                        + "WHERE i.current_stock <= i.reorder_level ORDER BY i.current_stock");
    }

    public List<Map<String, Object>> outstandingReceivables() throws SQLException {
        return Database.queryMaps(
                "SELECT ar.ar_id, ar.invoice_id, u.name AS customer_name, ar.amount_due, ar.due_date, "
                        + "(ar.due_date < CURRENT_DATE) AS overdue "
                        + "FROM accounts_receivable ar "
                        + "JOIN invoices inv ON inv.invoice_id = ar.invoice_id "
                        + "JOIN orders o ON o.order_id = inv.order_id "
                        + "JOIN users u ON u.user_id = o.customer_id "
                        + "WHERE NOT ar.is_paid ORDER BY ar.due_date");
    }
}