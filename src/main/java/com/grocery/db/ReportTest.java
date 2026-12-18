package com.grocery.db;

public class ReportTest {
    public static void main(String[] args) throws Exception {
        ReportDAO r = new ReportDAO();
        System.out.println("Summary:     " + r.summary());
        System.out.println("Sales/day:   " + r.salesByDay(30));
        System.out.println("Top items:   " + r.topProducts(5));
        System.out.println("Low stock:   " + r.lowStock());
        System.out.println("Receivables: " + r.outstandingReceivables());
        System.out.println("All orders:  " + new OrderDAO().listOrders(null));
        System.out.println("Manager login ok: "
                + (new UserDAO().authenticateManager("admin@store.com", "YourPassword") != null));
    }
}