package com.grocery.models;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class Receipt implements Serializable {
    private int receiptId;
    private int orderId;
    private int customerId;
    private Date receiptDate;
    private double totalAmount;
    private String paymentMethod;
    private List<Product> products;
    private List<Integer> quantities;

    public Receipt(int receiptId, int orderId, int customerId, double totalAmount,
            String paymentMethod, List<Product> products, List<Integer> quantities) {
        this.receiptId = receiptId;
        this.orderId = orderId;
        this.customerId = customerId;
        this.receiptDate = new Date();
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.products = products;
        this.quantities = quantities;
    }

    public String generateReceipt() {
        StringBuilder receipt = new StringBuilder();
        receipt.append("\n" + "=".repeat(40) + "\n");
        receipt.append("           GROCERY STORE RECEIPT\n");
        receipt.append("=".repeat(40) + "\n");
        receipt.append("Receipt #: ").append(receiptId).append("\n");
        receipt.append("Order #: ").append(orderId).append("\n");
        receipt.append("Customer ID: ").append(customerId).append("\n");
        receipt.append("Date: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(receiptDate)).append("\n");
        receipt.append("Payment Method: ").append(paymentMethod).append("\n");
        receipt.append("-".repeat(40) + "\n");
        receipt.append("ITEMS:\n");

        for (int i = 0; i < products.size(); i++) {
            double itemTotal = products.get(i).getPrice() * quantities.get(i);
            receipt.append("  • ").append(products.get(i).getName())
                    .append(" x").append(quantities.get(i))
                    .append(" @ $").append(String.format("%.2f", products.get(i).getPrice()))
                    .append(" = $").append(String.format("%.2f", itemTotal)).append("\n");
        }

        receipt.append("-".repeat(40) + "\n");
        receipt.append("TOTAL: $").append(String.format("%.2f", totalAmount)).append("\n");
        receipt.append("=".repeat(40) + "\n");
        receipt.append("Thank you for shopping with us!\n");
        receipt.append("=".repeat(40) + "\n");

        return receipt.toString();
    }

    public int getReceiptId() {
        return receiptId;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public Date getReceiptDate() {
        return receiptDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}
