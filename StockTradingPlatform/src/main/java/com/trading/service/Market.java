package com.trading.service;

import com.trading.model.Stock;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Holds the list of tradable stocks and simulates market movement.
 */
public class Market {

    private final Map<String, Stock> stocks;

    public Market() {
        this.stocks = new LinkedHashMap<>();
        loadDefaultStocks();
    }

    private void loadDefaultStocks() {
        addStock(new Stock("AAPL", "Apple Inc.", 195.00));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 165.00));
        addStock(new Stock("MSFT", "Microsoft Corp.", 430.00));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 185.00));
        addStock(new Stock("TSLA", "Tesla Inc.", 250.00));
        addStock(new Stock("NVDA", "NVIDIA Corp.", 130.00));
        addStock(new Stock("NFLX", "Netflix Inc.", 680.00));
        addStock(new Stock("META", "Meta Platforms Inc.", 500.00));
    }

    public void addStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    public Stock getStock(String symbol) {
        Stock stock = stocks.get(symbol.toUpperCase());
        if (stock == null) {
            throw new IllegalArgumentException("Unknown stock symbol: " + symbol);
        }
        return stock;
    }

    public boolean hasStock(String symbol) {
        return stocks.containsKey(symbol.toUpperCase());
    }

    public Map<String, Stock> getAllStocks() {
        return stocks;
    }

    /** Advances the simulated market by one tick, updating every stock's price. */
    public void simulateMarket() {
        stocks.values().forEach(Stock::updatePrice);
    }

    public void displayMarket() {
        System.out.println("\n===================== MARKET DATA =====================");
        System.out.printf("%-6s %-22s %10s %12s%n", "SYM", "COMPANY", "PRICE", "CHANGE");
        System.out.println("---------------------------------------------------------");
        for (Stock stock : stocks.values()) {
            System.out.println(stock);
        }
        System.out.println("=========================================================");
    }
}
