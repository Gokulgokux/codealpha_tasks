package com.trading.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Base class for a stock transaction (buy or sell). Demonstrates
 * inheritance/polymorphism: subclasses implement execute() differently.
 */
public abstract class Transaction {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    protected final String userId;
    protected final String stockSymbol;
    protected final int quantity;
    protected final double price;
    protected final LocalDateTime timestamp;

    protected Transaction(String userId, String stockSymbol, int quantity, double price) {
        this(userId, stockSymbol, quantity, price, LocalDateTime.now());
    }

    /** Constructor used when reconstructing a transaction from persisted storage, with its original timestamp. */
    protected Transaction(String userId, String stockSymbol, int quantity, double price, LocalDateTime timestamp) {
        this.userId = userId;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.timestamp = timestamp;
    }

    /** Executes the transaction against the given user, mutating their cash/holdings. */
    public abstract void execute(User user);

    /** A short label such as "BUY" or "SELL", used for display and persistence. */
    public abstract String getType();

    public double getTotalAmount() {
        return quantity * price;
    }

    public String getUserId() {
        return userId;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    @Override
    public String toString() {
        return String.format("[%s] %-4s %5d x %-6s @ $%8.2f = $%10.2f",
                getFormattedTimestamp(), getType(), quantity, stockSymbol, price, getTotalAmount());
    }
}
