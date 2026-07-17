package com.trading.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a platform user: their identity, cash balance and holdings.
 * Transaction history and valuation logic live in the service layer (Portfolio-related
 * behaviour is intentionally kept simple here so User stays a plain data/identity class).
 */
public class User {

    private final String userId;
    private final String username;
    private double cashBalance;
    private final Map<String, Holding> holdings; // key = stock symbol

    public User(String userId, String username, double startingCashBalance) {
        this.userId = userId;
        this.username = username;
        this.cashBalance = startingCashBalance;
        this.holdings = new LinkedHashMap<>();
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive");
        this.cashBalance += amount;
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive");
        if (amount > cashBalance) throw new IllegalStateException("Insufficient cash balance");
        this.cashBalance -= amount;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public double getCashBalance() {
        return cashBalance;
    }

    void setCashBalance(double cashBalance) { // package-private, used by transactions
        this.cashBalance = cashBalance;
    }

    public Map<String, Holding> getHoldings() {
        return holdings;
    }

    @Override
    public String toString() {
        return String.format("User{id=%s, username=%s, cash=$%.2f}", userId, username, cashBalance);
    }
}
