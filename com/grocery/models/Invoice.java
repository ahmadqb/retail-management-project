package com.grocery.models;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Invoice {
    private int invoiceId;
    private Date invoiceDate;
    private double totalAmount;
    private Order order;

    public Invoice(int invoiceId, Date invoiceDate, double totalAmount, Order order) {
        this.invoiceId = invoiceId;
        this.invoiceDate = invoiceDate;
        this.totalAmount = totalAmount;
        this.order = order;
    }

    public String generateInvoice() {
        StringBuilder invoice = new StringBuilder();
        invoice.append("\n=== INVOICE ===\n");
        invoice.append("Invoice ID: ").append(invoiceId).append("\n");
        invoice.append("Date: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(invoiceDate)).append("\n");
        invoice.append("Order ID: ").append(order.getOrderId()).append("\n");
        invoice.append("Items:\n");

        for (OrderItem item : order.getOrderItems()) {
            invoice.append("  • ").append(item.getProduct().getName())
                    .append(" (x").append(item.getQuantity()).append(")")
                    .append(" - $").append(String.format("%.2f", item.calculateSubtotal())).append("\n");
        }

        invoice.append("Total Amount: $").append(String.format("%.2f", totalAmount)).append("\n");
        invoice.append("================\n");
        return invoice.toString();
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public Date getInvoiceDate() {
        return invoiceDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Order getOrder() {
        return order;
    }
}