package com.grocery.models;

public class Customer extends User {
    private int customerId;
    private String address;

    public Customer(int userId, String name, String email, String password,
            int customerId, String address) {
        super(userId, name, email, password);
        this.customerId = customerId;
        this.address = address;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getAddress() {
        return address;
    }
}
