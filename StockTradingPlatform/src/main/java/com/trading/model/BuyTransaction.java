package com.trading.model;

import java.time.LocalDateTime;

/**
 * A transaction representing the purchase of shares.
 */
public class BuyTransaction extends Transaction {

    public BuyTransaction(String userId, String stockSymbol, int quantity, double price) {
        super(userId, stockSymbol, quantity, price);
    }

    public BuyTransaction(String userId, String stockSymbol, int quantity, double price, LocalDateTime timestamp) {
        super(userId, stockSymbol, quantity, price, timestamp);
    }

    @Override
    public void execute(User user) {
        double cost = getTotalAmount();
        if (cost > user.getCashBalance()) {
            throw new IllegalStateException("Insufficient funds: need $" + String.format("%.2f", cost)
                    + " but only have $" + String.format("%.2f", user.getCashBalance()));
        }
        user.withdraw(cost);
        Holding existing = user.getHoldings().get(stockSymbol);
        if (existing == null) {
            user.getHoldings().put(stockSymbol, new Holding(stockSymbol, quantity, price));
        } else {
            existing.addShares(quantity, price);
        }
    }

    @Override
    public String getType() {
        return "BUY";
    }
}
