package com.trading.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a single tradable stock in the simulated market.
 */
public class Stock {

    private final String symbol;
    private final String companyName;
    private double currentPrice;
    private double previousClose;
    private final List<Double> priceHistory;
    private static final Random RANDOM = new Random();

    public Stock(String symbol, String companyName, double startingPrice) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.currentPrice = startingPrice;
        this.previousClose = startingPrice;
        this.priceHistory = new ArrayList<>();
        this.priceHistory.add(startingPrice);
    }

    /**
     * Simulates a small random price fluctuation (a simple random-walk model).
     * Prices are not allowed to fall below 0.01.
     */
    public void updatePrice() {
        this.previousClose = this.currentPrice;
        double changePercent = (RANDOM.nextDouble() * 6.0) - 3.0; // -3% to +3%
        double newPrice = currentPrice * (1 + changePercent / 100.0);
        this.currentPrice = Math.max(0.01, round2(newPrice));
        this.priceHistory.add(this.currentPrice);
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public double getDailyChange() {
        return round2(currentPrice - previousClose);
    }

    public double getDailyChangePercent() {
        if (previousClose == 0) return 0;
        return round2((getDailyChange() / previousClose) * 100.0);
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public double getPreviousClose() {
        return previousClose;
    }

    public List<Double> getPriceHistory() {
        return priceHistory;
    }

    @Override
    public String toString() {
        String arrow = getDailyChange() >= 0 ? "+" : "";
        return String.format("%-6s %-22s $%9.2f  %s%.2f (%s%.2f%%)",
                symbol, companyName, currentPrice, arrow, getDailyChange(), arrow, getDailyChangePercent());
    }
}
