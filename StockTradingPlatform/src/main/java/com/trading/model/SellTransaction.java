package com.trading.model;

import java.time.LocalDateTime;

/**
 * A transaction representing the sale of shares.
 */
public class SellTransaction extends Transaction {

    public SellTransaction(String userId, String stockSymbol, int quantity, double price) {
        super(userId, stockSymbol, quantity, price);
    }

    public SellTransaction(String userId, String stockSymbol, int quantity, double price, LocalDateTime timestamp) {
        super(userId, stockSymbol, quantity, price, timestamp);
    }

    @Override
    public void execute(User user) {
        Holding holding = user.getHoldings().get(stockSymbol);
        if (holding == null || holding.getQuantity() < quantity) {
            int owned = holding == null ? 0 : holding.getQuantity();
            throw new IllegalStateException("Insufficient shares: trying to sell " + quantity
                    + " but only own " + owned);
        }
        holding.removeShares(quantity);
        if (holding.getQuantity() == 0) {
            user.getHoldings().remove(stockSymbol);
        }
        user.deposit(getTotalAmount());
    }

    @Override
    public String getType() {
        return "SELL";
    }
}
