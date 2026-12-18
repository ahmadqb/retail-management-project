package com.grocery.db;

import com.grocery.models.Customer;

import java.util.Map;

public class OrderTest {
    public static void main(String[] args) throws Exception {
        CustomerDAO customers = new CustomerDAO();
        ProductDAO products = new ProductDAO();
        OrderDAO orders = new OrderDAO();

        String email = "test" + System.currentTimeMillis() + "@mail.com";
        Customer c = customers.register("Test Customer", email, "secret123", "12 Test Street");
        System.out.println("Registered customer ID " + c.getCustomerId());

        System.out.println("Login ok: " + (customers.authenticate(email, "secret123") != null));
        System.out.println("Wrong password rejected: " + (customers.authenticate(email, "nope") == null));

        System.out.println("Stock before: " + products.findById(1).getQuantity());
        int orderId = orders.placeOrder(c.getCustomerId(), Map.of(1, 5), "Card");
        System.out.println("Placed order " + orderId);
        System.out.println("Stock after: " + products.findById(1).getQuantity());

        try {
            orders.placeOrder(c.getCustomerId(), Map.of(1, 9999), "Cash");
        } catch (IllegalStateException e) {
            System.out.println("Correctly rejected: " + e.getMessage());
        }
        System.out.println("Stock unchanged after failed order: " + products.findById(1).getQuantity());
    }
}