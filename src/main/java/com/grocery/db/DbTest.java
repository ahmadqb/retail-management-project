package com.grocery.db;

import com.grocery.models.Product;

public class DbTest {
    public static void main(String[] args) throws Exception {
        ProductDAO dao = new ProductDAO();

        int id = dao.insert(new Product(0, "Test Milk", 2.50, 40, "Dairy"));
        System.out.println("Inserted product with ID " + id);

        for (Product p : dao.findAll()) {
            System.out.println(p.getDetails());
        }
    }
}
