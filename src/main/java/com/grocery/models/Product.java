package com.grocery.models;

import java.io.Serializable;

public class Product implements Serializable {
    private int productId;
    private String name;
    private double price;
    private int quantity;
    private String category;

    public Product(int productId, String name, double price, int quantity, String category) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
    }

    public String getDetails() {
        return String.format("ID: %d, Name: %s, Price: $%.2f, Qty: %d, Category: %s",
                productId, name, price, quantity, category);
    }

    public int getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
