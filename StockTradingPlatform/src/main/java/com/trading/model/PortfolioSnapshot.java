package com.trading.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * A point-in-time record of a user's total portfolio value, used to
 * chart performance over time.
 */
public class PortfolioSnapshot {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String userId;
    private final LocalDateTime timestamp;
    private final double cashBalance;
    private final double holdingsValue;
    private final double totalValue;

    public PortfolioSnapshot(String userId, double cashBalance, double holdingsValue) {
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
        this.cashBalance = cashBalance;
        this.holdingsValue = holdingsValue;
        this.totalValue = cashBalance + holdingsValue;
    }

    public PortfolioSnapshot(String userId, LocalDateTime timestamp, double cashBalance, double holdingsValue) {
        this.userId = userId;
        this.timestamp = timestamp;
        this.cashBalance = cashBalance;
        this.holdingsValue = holdingsValue;
        this.totalValue = cashBalance + holdingsValue;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public double getHoldingsValue() {
        return holdingsValue;
    }

    public double getTotalValue() {
        return totalValue;
    }

    @Override
    public String toString() {
        return String.format("[%s] Cash: $%.2f | Holdings: $%.2f | Total: $%.2f",
                getFormattedTimestamp(), cashBalance, holdingsValue, totalValue);
    }
}
