package com.trading.ui;

import com.trading.model.Transaction;
import com.trading.model.User;
import com.trading.persistence.FileStorage;
import com.trading.persistence.PersistenceManager;
import com.trading.service.Portfolio;
import com.trading.service.TradingPlatform;

import java.util.Scanner;

/**
 * Console entry point for the Stock Trading Platform simulation.
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final TradingPlatform PLATFORM = new TradingPlatform();
    private static final PersistenceManager STORAGE = new FileStorage("data");

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   Welcome to the Java Trading Platform  ");
        System.out.println("=========================================");

        loadData();

        boolean running = true;
        while (running) {
            System.out.println("\n1) Register\n2) Login\n3) Exit");
            System.out.print("Choose an option: ");
            String choice = SCANNER.nextLine().trim();

            switch (choice) {
                case "1" -> register();
                case "2" -> {
                    User user = login();
                    if (user != null) {
                        userSession(user);
                    }
                }
                case "3" -> {
                    saveData();
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
        SCANNER.close();
    }

    private static void loadData() {
        try {
            STORAGE.loadAll(PLATFORM);
            System.out.println("(Loaded saved data from ./data)");
        } catch (Exception e) {
            System.out.println("(No previous data found — starting fresh)");
        }
    }

    private static void saveData() {
        try {
            STORAGE.saveAll(PLATFORM);
            System.out.println("Data saved to ./data");
        } catch (Exception e) {
            System.out.println("Failed to save data: " + e.getMessage());
        }
    }

    private static void register() {
        System.out.print("Choose a username: ");
        String username = SCANNER.nextLine().trim();
        if (PLATFORM.findUserByUsername(username) != null) {
            System.out.println("That username is already taken.");
            return;
        }
        System.out.print("Starting cash balance (e.g. 10000): $");
        double startingCash;
        try {
            startingCash = Double.parseDouble(SCANNER.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount, defaulting to $10,000.");
            startingCash = 10000;
        }
        User user = PLATFORM.registerUser(username, startingCash);
        System.out.println("Registered! Your user ID is " + user.getUserId()
                + " with $" + String.format("%.2f", user.getCashBalance()) + " cash.");
    }

    private static User login() {
        System.out.print("Username: ");
        String username = SCANNER.nextLine().trim();
        User user = PLATFORM.findUserByUsername(username);
        if (user == null) {
            System.out.println("No such user. Please register first.");
            return null;
        }
        System.out.println("Welcome back, " + user.getUsername() + "!");
        return user;
    }

    private static void userSession(User user) {
        boolean inSession = true;
        while (inSession) {
            System.out.println("\n--- " + user.getUsername() + "'s Menu ---");
            System.out.println("1) View Market Data");
            System.out.println("2) Buy Stock");
            System.out.println("3) Sell Stock");
            System.out.println("4) View Portfolio");
            System.out.println("5) View Transaction History");
            System.out.println("6) View Performance History");
            System.out.println("7) Simulate Market Tick (advance prices)");
            System.out.println("8) Record Portfolio Snapshot");
            System.out.println("9) Logout");
            System.out.print("Choose an option: ");
            String choice = SCANNER.nextLine().trim();

            Portfolio portfolio = PLATFORM.getPortfolio(user);

            switch (choice) {
                case "1" -> PLATFORM.displayMarket();
                case "2" -> buyFlow(user);
                case "3" -> sellFlow(user);
                case "4" -> portfolio.display(PLATFORM.getMarket());
                case "5" -> portfolio.displayTransactionHistory();
                case "6" -> portfolio.displayPerformanceHistory();
                case "7" -> {
                    PLATFORM.tickMarket();
                    System.out.println("Market prices updated.");
                    PLATFORM.displayMarket();
                }
                case "8" -> {
                    portfolio.recordSnapshot(PLATFORM.getMarket());
                    System.out.println("Snapshot recorded.");
                }
                case "9" -> {
                    saveData();
                    inSession = false;
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
    }

    private static void buyFlow(User user) {
        PLATFORM.displayMarket();
        System.out.print("Enter stock symbol to buy: ");
        String symbol = SCANNER.nextLine().trim().toUpperCase();
        System.out.print("Enter quantity: ");
        int quantity;
        try {
            quantity = Integer.parseInt(SCANNER.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity.");
            return;
        }
        try {
            Transaction tx = PLATFORM.buyStock(user, symbol, quantity);
            System.out.println("Success: " + tx);
        } catch (Exception e) {
            System.out.println("Buy failed: " + e.getMessage());
        }
    }

    private static void sellFlow(User user) {
        System.out.print("Enter stock symbol to sell: ");
        String symbol = SCANNER.nextLine().trim().toUpperCase();
        System.out.print("Enter quantity: ");
        int quantity;
        try {
            quantity = Integer.parseInt(SCANNER.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid quantity.");
            return;
        }
        try {
            Transaction tx = PLATFORM.sellStock(user, symbol, quantity);
            System.out.println("Success: " + tx);
        } catch (Exception e) {
            System.out.println("Sell failed: " + e.getMessage());
        }
    }
}
