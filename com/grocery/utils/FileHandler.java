package com.grocery.utils;

import com.grocery.Store;
import com.grocery.models.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String PRODUCTS_FILE = "products.dat";
    private static final String ORDERS_FILE = "orders.dat";
    private static final String INVENTORY_FILE = "inventory.dat";
    private static final String RECEIPTS_FILE = "receipts.dat";

    public static void saveData(Store store) {
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PRODUCTS_FILE))) {
                oos.writeObject(store.products);
            }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ORDERS_FILE))) {
                oos.writeObject(store.orders);
            }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(INVENTORY_FILE))) {
                oos.writeObject(store.inventory);
            }
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RECEIPTS_FILE))) {
                oos.writeObject(store.receipts);
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    public static void loadData(Store store) {
        // Load products
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(PRODUCTS_FILE))) {
            store.products = (List<Product>) ois.readObject();
        } catch (FileNotFoundException e) {
            System.out.println("No existing data found. Starting fresh.");
            createSampleData(store);
            return; // Stop loading other files if starting fresh
        } catch (IOException | ClassNotFoundException e) {
            createSampleData(store);
            return;
        }

        // Load orders & update nextOrderId
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ORDERS_FILE))) {
            store.orders = (List<Order>) ois.readObject();
            for (Order order : store.orders) {
                if (order.getOrderId() >= store.nextOrderId) {
                    store.nextOrderId = order.getOrderId() + 1;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            store.orders = new ArrayList<>();
        }

        // Load inventory
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(INVENTORY_FILE))) {
            store.inventory = (List<Inventory>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            store.inventory = new ArrayList<>();
        }

        // Load receipts & update nextReceiptId
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RECEIPTS_FILE))) {
            store.receipts = (List<Receipt>) ois.readObject();
            for (Receipt receipt : store.receipts) {
                if (receipt.getReceiptId() >= store.nextReceiptId) {
                    store.nextReceiptId = receipt.getReceiptId() + 1;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            store.receipts = new ArrayList<>();
        }
    }

    private static void createSampleData(Store store) {
        store.clearData();
        // Add your sample data logic here if you want it
    }
}