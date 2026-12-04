package com.grocery.models;

import java.io.Serializable;

public class Inventory implements Serializable {
    private Product product;
    private int currentStock;
    private int reorderLevel;

    public Inventory(Product product, int currentStock, int reorderLevel) {
        this.product = product;
        this.currentStock = currentStock;
        this.reorderLevel = reorderLevel;
    }

    public boolean checkStock() {
        return currentStock >= reorderLevel;
    }

    public void setCurrentStock(int newStock) {
        this.currentStock = newStock;
    }

    public Product getProduct() {
        return product;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }
}
