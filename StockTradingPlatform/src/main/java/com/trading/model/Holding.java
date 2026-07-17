package com.trading.model;

/**
 * Represents a user's position in a single stock: quantity owned and
 * the average price paid per share.
 */
public class Holding {

    private final String stockSymbol;
    private int quantity;
    private double avgBuyPrice;

    public Holding(String stockSymbol, int quantity, double avgBuyPrice) {
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.avgBuyPrice = avgBuyPrice;
    }

    /**
     * Adds shares to the holding and recalculates the weighted average buy price.
     */
    public void addShares(int qty, double price) {
        double totalCost = (this.avgBuyPrice * this.quantity) + (price * qty);
        this.quantity += qty;
        this.avgBuyPrice = totalCost / this.quantity;
    }

    /**
     * Removes shares from the holding (average buy price is unaffected by sells).
     */
    public void removeShares(int qty) {
        if (qty > this.quantity) {
            throw new IllegalArgumentException("Cannot remove more shares than owned");
        }
        this.quantity -= qty;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAvgBuyPrice() {
        return avgBuyPrice;
    }

    public double getCostBasis() {
        return quantity * avgBuyPrice;
    }

    public double getMarketValue(double currentPrice) {
        return quantity * currentPrice;
    }

    public double getProfitLoss(double currentPrice) {
        return getMarketValue(currentPrice) - getCostBasis();
    }
}
