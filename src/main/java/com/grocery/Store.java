package com.grocery;

import com.grocery.models.*;
import java.util.ArrayList;
import java.util.List;

public class Store {
    // Data Lists
    public List<Product> products = new ArrayList<>();
    public List<Order> orders = new ArrayList<>();
    public List<Inventory> inventory = new ArrayList<>();
    public List<Receipt> receipts = new ArrayList<>();
    public List<DeliveryNote> deliveryNotes = new ArrayList<>();
    public List<AccountsReceivable> accountsReceivable = new ArrayList<>();

    // Counters
    public int currentUserId = 1000;
    public int nextOrderId = 1;
    public int nextReceiptId = 1000;

    // Helper to clear data (useful for testing)
    public void clearData() {
        products.clear();
        orders.clear();
        inventory.clear();
        receipts.clear();
        deliveryNotes.clear();
        accountsReceivable.clear();
    }
}