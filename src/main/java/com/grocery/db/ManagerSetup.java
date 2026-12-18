package com.grocery.db;

public class ManagerSetup {
    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            System.out.println("Usage: ManagerSetup <name> <email> <password>");
            return;
        }
        int id = new UserDAO().createManager(args[0], args[1], args[2]);
        System.out.println("Manager created with ID " + id);
    }
}
