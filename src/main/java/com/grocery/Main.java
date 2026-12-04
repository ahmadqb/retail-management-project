package com.grocery;

import com.grocery.models.*;
import com.grocery.utils.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;

// Main Application Class
public class Main {
    private static final String PRODUCTS_FILE = "products.dat";
    private static final String ORDERS_FILE = "orders.dat";
    private static final String INVENTORY_FILE = "inventory.dat";
    private static final String RECEIPTS_FILE = "receipts.dat";
    private static final Scanner scanner = new Scanner(System.in);

    private static Store store = new Store();

    public static void main(String[] args) {
        System.out.println("=== Grocery Store Management System ===");
        FileHandler.loadData(store);

        boolean running = true;
        while (running) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Manager Login");
            System.out.println("2. Customer Registration/Login");
            System.out.println("3. View Products as Guest");
            System.out.println("4. Generate Receipt");
            System.out.println("5. Exit");
            System.out.print("Select option: ");

            int choice = InputHelper.getIntInput("");

            switch (choice) {
                case 1:
                    managerOperations();
                    break;
                case 2:
                    customerOperations();
                    break;
                case 3:
                    viewProducts();
                    break;
                case 4:
                    generateReceiptMenu();
                    break;
                case 5:
                    FileHandler.saveData(store);
                    running = false;
                    System.out.println("Thank you for using our system!");
                    break;
                default:
                    System.out.println("Invalid option!");
            }
        }
        scanner.close();
    }

    // ========== Generate Receipt Menu
    private static void generateReceiptMenu() {
        System.out.println("\n=== GENERATE RECEIPT ===");

        if (store.receipts.isEmpty()) {
            System.out.println("No receipts available. Make a purchase first.");
            return;
        }

        System.out.println("Available Receipts:");
        for (int i = 0; i < store.receipts.size(); i++) {
            Receipt r = store.receipts.get(i);
            System.out.println((i + 1) + ". Receipt #" + r.getReceiptId() +
                    " - Order #" + r.getOrderId() +
                    " - Amount: $" + String.format("%.2f", r.getTotalAmount()));
        }

        System.out.print("Select receipt to generate (0 to cancel): ");
        int choice = InputHelper.getIntInput("enter your choice: ");

        if (choice > 0 && choice <= store.receipts.size()) {
            Receipt receipt = store.receipts.get(choice - 1);
            System.out.println("\n" + receipt.generateReceipt());
        } else if (choice != 0) {
            System.out.println("Invalid selection!");
        }
    }

    // ========== Manager Operations
    private static void managerOperations() {
        System.out.print("Enter manager password: ");
        String password = scanner.nextLine();

        if (!"admin123".equals(password)) {
            System.out.println("Invalid password!");
            return;
        }

        boolean inManagerMenu = true;
        while (inManagerMenu) {
            System.out.println("\n=== MANAGER MENU ===");
            System.out.println("1. Add New Product");
            System.out.println("2. Update Product");
            System.out.println("3. Delete Product");
            System.out.println("4. View Inventory");
            System.out.println("5. Generate Sales Report");
            System.out.println("6. Generate Inventory Report");
            System.out.println("7. View All Orders");
            System.out.println("8. View Delivery Notes");
            System.out.println("9. View Accounts Receivable");
            System.out.println("10. Back to Main Menu");
            System.out.print("Select option: ");

            int choice = InputHelper.getIntInput("enter your choice: ");

            switch (choice) {
                case 1:
                    addNewProduct();
                    break;
                case 2:
                    updateProduct();
                    break;
                case 3:
                    deleteProduct();
                    break;
                case 4:
                    viewInventory();
                    break;
                case 5:
                    generateSalesReport();
                    break;
                case 6:
                    generateInventoryReport();
                    break;
                case 7:
                    viewAllOrders();
                    break;
                case 8:
                    viewDeliveryNotes();
                    break;
                case 9:
                    viewAccountsReceivable();
                    break;
                case 10:
                    inManagerMenu = false;
                    break;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    // ========== Add New Product
    private static void addNewProduct() {
        System.out.println("\n=== ADD NEW PRODUCT ===");

        System.out.print("Enter product name: ");
        String name = scanner.nextLine();

        System.out.print("Enter product price: ");
        double price = InputHelper.getDoubleInput("enter product price: ");

        System.out.print("Enter initial quantity: ");
        int quantity = InputHelper.getIntInput("enter initial quantity: ");

        System.out.print("Enter category: ");
        String category = scanner.nextLine();

        int productId = store.products.size() + 1;
        Product newProduct = new Product(productId, name, price, quantity, category);
        store.products.add(newProduct);

        Inventory inventoryItem = new Inventory(newProduct, quantity, 10);
        store.inventory.add(inventoryItem);

        System.out.println("Product added successfully! Product ID: " + productId);
        FileHandler.saveData(store);
    }

    // ==========Update Product
    private static void updateProduct() {
        System.out.println("\n=== UPDATE PRODUCT ===");
        viewProducts();

        System.out.print("Enter product ID to update: ");
        int productId = InputHelper.getIntInput("enter product ID to update: ");

        Product product = findProductById(productId);
        if (product == null) {
            System.out.println("Product not found!");
            return;
        }

        System.out.println("Current details: " + product.getDetails());
        System.out.println("What do you want to update?");
        System.out.println("1. Name");
        System.out.println("2. Price");
        System.out.println("3. Quantity");
        System.out.println("4. Category");
        System.out.print("Select: ");

        int choice = InputHelper.getIntInput("enter your choice: ");
        scanner.nextLine();

        switch (choice) {
            case 1:
                System.out.print("Enter new name: ");
                product.setName(scanner.nextLine());
                break;
            case 2:
                System.out.print("Enter new price: ");
                double newPrice = InputHelper.getDoubleInput("enter new price: ");
                product.setPrice(newPrice);
                break;
            case 3:
                System.out.print("Enter new quantity: ");
                int newQty = InputHelper.getIntInput("enter new quantity: ");
                // Update both product and inventory
                product.setQuantity(newQty);

                Inventory invItem = findInventoryByProduct(product);
                if (invItem != null) {
                    invItem.setCurrentStock(newQty);
                    System.out.println("Stock updated in inventory.");
                }
                break;
            case 4:
                System.out.print("Enter new category: ");
                product.setCategory(scanner.nextLine());
                break;
            default:
                System.out.println("Invalid option!");
                return;
        }

        System.out.println("Product updated successfully!");
        FileHandler.saveData(store);
    }

    // ========== Delete Product
    private static void deleteProduct() {
        System.out.println("\n=== DELETE PRODUCT ===");
        viewProducts();

        System.out.print("Enter product ID to delete: ");
        int productId = InputHelper.getIntInput("enter product ID to delete: ");

        Product product = findProductById(productId);
        if (product == null) {
            System.out.println("Product not found!");
            return;
        }

        // Check if product is in any order
        boolean inOrder = false;
        for (Order order : store.orders) {
            for (OrderItem item : order.getOrderItems()) {
                if (item.getProduct().getProductId() == productId) {
                    inOrder = true;
                    break;
                }
            }
            if (inOrder)
                break;
        }

        if (inOrder) {
            System.out.println("Cannot delete product. It exists in customer orders.");
            return;
        }

        store.products.remove(product);

        Inventory invToRemove = findInventoryByProduct(product);
        if (invToRemove != null) {
            store.inventory.remove(invToRemove);
        }

        System.out.println("Product deleted successfully!");
        FileHandler.saveData(store);
    }

    // ========== View Inventory
    private static void viewInventory() {
        System.out.println("\n=== INVENTORY REPORT ===");
        System.out.printf("%-5s %-20s %-10s %-10s %-15s\n",
                "ID", "Product Name", "Stock", "Reorder", "Status");
        System.out.println("-".repeat(60));

        for (Inventory inv : store.inventory) {
            Product p = inv.getProduct();
            String status = inv.checkStock() ? "OK" : "LOW STOCK";
            System.out.printf("%-5d %-20s %-10d %-10d %-15s\n",
                    p.getProductId(), p.getName(),
                    inv.getCurrentStock(), inv.getReorderLevel(), status);
        }
    }

    // ========== Generate Sales Report
    private static void generateSalesReport() {
        System.out.println("\n=== SALES REPORT ===");

        if (store.orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }

        double totalSales = 0;
        int orderCount = 0;

        System.out.println("Recent Orders:");
        System.out.println("-".repeat(60));

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Order order : store.orders) {
            if (!order.getStatus().equals("Cancelled")) {
                System.out.println("Order ID: " + order.getOrderId() +
                        ", Date: " + sdf.format(order.getOrderDate()) +
                        ", Total: $" + String.format("%.2f", order.calculateTotal()) +
                        ", Status: " + order.getStatus());
                totalSales += order.calculateTotal();
                orderCount++;
            }
        }

        System.out.println("-".repeat(60));
        System.out.println("Total Orders: " + orderCount);
        System.out.println("Total Sales: $" + String.format("%.2f", totalSales));
    }

    // ========== Generate Inventory Report
    private static void generateInventoryReport() {
        System.out.println("\n=== INVENTORY REPORT ===");

        double totalValue = 0;
        List<Product> lowStock = new ArrayList<>();

        System.out.printf("%-5s %-20s %-10s %-10s %-15s\n",
                "ID", "Product Name", "Category", "Stock", "Value");
        System.out.println("-".repeat(60));

        for (Inventory inv : store.inventory) {
            Product p = inv.getProduct();
            double value = p.getPrice() * inv.getCurrentStock();
            totalValue += value;

            if (inv.getCurrentStock() < inv.getReorderLevel()) {
                lowStock.add(p);
            }

            System.out.printf("%-5d %-20s %-10s %-10d $%-14.2f\n",
                    p.getProductId(), p.getName(), p.getCategory(),
                    inv.getCurrentStock(), value);
        }

        System.out.println("-".repeat(60));
        System.out.printf("Total Inventory Value: $%.2f\n", totalValue);

        if (!lowStock.isEmpty()) {
            System.out.println("\n⚠ LOW STOCK ALERT ⚠");
            for (Product p : lowStock) {
                Inventory inv = findInventoryByProduct(p);
                System.out.println(p.getName() + " - Only " + inv.getCurrentStock() + " left!");
            }
        }
    }

    // ========== Customer Operations
    private static void customerOperations() {
        System.out.println("\n=== CUSTOMER MENU ===");
        System.out.println("1. Register New Customer");
        System.out.println("2. Existing Customer");
        System.out.println("3. Back to Main Menu");
        System.out.print("Select: ");

        int choice = InputHelper.getIntInput("enter your choice: ");
        scanner.nextLine(); // Clear buffer

        if (choice == 1) {
            registerCustomer();
        } else if (choice == 2) {
            // Simple login for demo
            System.out.print("Enter customer ID: ");
            int custId = InputHelper.getIntInput("enter customer ID: ");
            Customer customer = new Customer(custId, "Customer", "customer@email.com",
                    "pass", custId, "123 Street");
            customerMenu(customer);
        } else {
            return;
        }
    }

    private static void customerMenu(Customer customer) {
        boolean inCustomerMenu = true;
        while (inCustomerMenu) {
            System.out.println("\n=== CUSTOMER PORTAL ===");
            System.out.println("1. View Products");
            System.out.println("2. Place Order");
            System.out.println("3. View My Orders");
            System.out.println("4. View My Receipts");
            System.out.println("5. Back to Main Menu");
            System.out.print("Select: ");

            int choice = InputHelper.getIntInput("enter your choice: ");

            switch (choice) {
                case 1:
                    viewProducts();
                    break;
                case 2:
                    placeOrder(customer);
                    break;
                case 3:
                    viewCustomerOrders(customer);
                    break;
                case 4:
                    viewCustomerReceipts(customer);
                    break;
                case 5:
                    inCustomerMenu = false;
                    break;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    // ========== Place Order
    private static void placeOrder(Customer customer) {
        System.out.println("\n=== PLACE ORDER ===");
        viewProducts();

        List<OrderItem> orderItems = new ArrayList<>();
        boolean adding = true;

        while (adding) {

            int productId = InputHelper.getIntInput("enter product ID: ");

            if (productId == 0) {
                adding = false;
                continue;
            }

            Product product = findProductById(productId);
            if (product == null) {
                System.out.println("Product not found!");
                continue;
            }

            int quantity = InputHelper.getIntInput("enter quantity: ");

            Inventory inv = findInventoryByProduct(product);
            if (inv == null || inv.getCurrentStock() < quantity) {
                System.out.println("Insufficient stock! Available: " +
                        (inv != null ? inv.getCurrentStock() : 0));
                continue;
            }

            orderItems.add(new OrderItem(product, quantity));
            System.out.println(product.getName() + " added to cart.");
        }

        if (orderItems.isEmpty()) {
            System.out.println("Order cancelled - no items selected.");
            return;
        }

        // Ask payment method BEFORE creating anything
        String paymentMethod = InputHelper.getStringInput("Payment method (Cash/Card/Credit): ").trim();
        if (paymentMethod.isEmpty()) {
            paymentMethod = "Cash";
        }
        boolean onCredit = paymentMethod.equalsIgnoreCase("Credit");

        // Create order and deduct stock
        Order order = new Order(store.nextOrderId++, new Date(), onCredit ? "Unpaid" : "Paid");
        for (OrderItem item : orderItems) {
            order.addOrderItem(item);
            Inventory inv = findInventoryByProduct(item.getProduct());
            if (inv != null) {
                inv.setCurrentStock(inv.getCurrentStock() - item.getQuantity());
            }
        }
        store.orders.add(order);

        // Invoice
        Invoice invoice = new Invoice(store.orders.size(), new Date(), order.calculateTotal(), order);
        System.out.println(invoice.generateInvoice());

        // Delivery note
        store.deliveryNotes.add(new DeliveryNote(
                store.deliveryNotes.size() + 1,
                order.getOrderId(),
                customer.getAddress()));

        // Accounts receivable only for credit orders
        if (onCredit) {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_MONTH, 30);
            store.accountsReceivable.add(new AccountsReceivable(
                    store.accountsReceivable.size() + 1,
                    invoice.getInvoiceId(),
                    invoice.getTotalAmount(),
                    cal.getTime()));
        }

        // Receipt
        List<Product> receiptProducts = new ArrayList<>();
        List<Integer> receiptQuantities = new ArrayList<>();
        for (OrderItem item : orderItems) {
            receiptProducts.add(item.getProduct());
            receiptQuantities.add(item.getQuantity());
        }
        Receipt receipt = new Receipt(
                store.nextReceiptId++,
                order.getOrderId(),
                customer.getCustomerId(),
                order.calculateTotal(),
                paymentMethod,
                receiptProducts,
                receiptQuantities);
        store.receipts.add(receipt);

        System.out.println("\nOrder placed successfully!");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Receipt #" + receipt.getReceiptId() + " generated");
        System.out.println(receipt.generateReceipt());

        FileHandler.saveData(store);
    }

    // ========== View Delivery Notes
    private static void viewDeliveryNotes() {
        System.out.println("\n=== DELIVERY NOTES ===");
        if (store.deliveryNotes.isEmpty()) {
            System.out.println("No delivery notes available.");
            return;
        }

        for (DeliveryNote note : store.deliveryNotes) {
            System.out.println("Delivery #" + note.getDeliveryId() +
                    " | Order #" + note.getOrderId() +
                    " | Address: " + note.getAddress() +
                    " | Status: " + note.getStatus());
        }
    }

    // ========== View Accounts Receivable
    private static void viewAccountsReceivable() {
        System.out.println("\n=== ACCOUNTS RECEIVABLE ===");
        if (store.accountsReceivable.isEmpty()) {
            System.out.println("No accounts receivable.");
            return;
        }

        double totalDue = 0;
        for (AccountsReceivable ar : store.accountsReceivable) {
            if (!ar.isPaid()) {
                System.out.println("Invoice #" + ar.getInvoiceId() +
                        " | Amount: $" + String.format("%.2f", ar.getAmountDue()) +
                        " | Due Date: " + ar.getDueDate() +
                        " | Status: " + (ar.isPaid() ? "PAID" : "DUE"));
                totalDue += ar.getAmountDue();
            }
        }
        System.out.println("Total Amount Due: $" + String.format("%.2f", totalDue));
    }

    // ========== View All Orders
    private static void viewAllOrders() {
        System.out.println("\n=== ALL ORDERS ===");
        if (store.orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }

        System.out.printf("%-10s %-15s %-10s %-15s\n",
                "Order ID", "Date", "Status", "Total");
        System.out.println("-".repeat(50));

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Order order : store.orders) {
            System.out.printf("%-10d %-15s %-10s $%-14.2f\n",
                    order.getOrderId(),
                    sdf.format(order.getOrderDate()),
                    order.getStatus(),
                    order.calculateTotal());
        }
    }

    private static void viewCustomerOrders(Customer customer) {
        System.out.println("\n=== MY ORDERS ===");
        List<Order> customerOrders = new ArrayList<>();
        for (Order order : store.orders) {
            // Simple demo - assume order IDs divisible by 2 are for this customer
            if (order.getOrderId() % 2 == 0) {
                customerOrders.add(order);
            }
        }

        if (customerOrders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }

        for (Order order : customerOrders) {
            System.out.println("Order #" + order.getOrderId() +
                    " - Date: " + new SimpleDateFormat("yyyy-MM-dd").format(order.getOrderDate()) +
                    " - Total: $" + String.format("%.2f", order.calculateTotal()) +
                    " - Status: " + order.getStatus());
        }
    }

    private static void viewCustomerReceipts(Customer customer) {
        System.out.println("\n=== MY RECEIPTS ===");
        List<Receipt> customerReceipts = new ArrayList<>();
        for (Receipt receipt : store.receipts) {
            if (receipt.getCustomerId() == customer.getCustomerId()) {
                customerReceipts.add(receipt);
            }
        }

        if (customerReceipts.isEmpty()) {
            System.out.println("No receipts found.");
            return;
        }

        for (Receipt receipt : customerReceipts) {
            System.out.println("Receipt #" + receipt.getReceiptId() +
                    " | Order #" + receipt.getOrderId() +
                    " | Amount: $" + String.format("%.2f", receipt.getTotalAmount()) +
                    " | Date: " + receipt.getReceiptDate());
        }
    }

    private static void viewProducts() {
        System.out.println("\n=== AVAILABLE PRODUCTS ===");
        if (store.products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }

        System.out.printf("%-5s %-20s %-15s %-10s %-10s\n",
                "ID", "Name", "Category", "Price", "Stock");
        System.out.println("-".repeat(60));

        for (Product product : store.products) {
            Inventory inv = findInventoryByProduct(product);
            int stock = (inv != null) ? inv.getCurrentStock() : 0;
            System.out.printf("%-5d %-20s %-15s $%-9.2f %-10d\n",
                    product.getProductId(), product.getName(),
                    product.getCategory(), product.getPrice(), stock);
        }
    }

    private static void registerCustomer() {
        System.out.println("\n=== CUSTOMER REGISTRATION ===");
        System.out.print("Enter name: ");
        String name = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter address: ");
        String address = scanner.nextLine();

        int customerId = store.currentUserId++;
        Customer customer = new Customer(customerId, name, email, "password",
                customerId, address);
        System.out.println("Registration successful! Customer ID: " + customerId);
        customerMenu(customer);
    }

    // ========== File Storage Operations

    private static void createSampleData() {
        store.products = new ArrayList<>();
        store.inventory = new ArrayList<>();
    }

    // ========== Helper Methods
    private static Product findProductById(int id) {
        for (Product p : store.products) {
            if (p.getProductId() == id) {
                return p;
            }
        }
        return null;
    }

    private static Inventory findInventoryByProduct(Product product) {
        if (product == null)
            return null;
        for (Inventory inv : store.inventory) {
            if (inv.getProduct() != null && inv.getProduct().getProductId() == product.getProductId()) {
                return inv;
            }
        }
        return null;
    }

}
