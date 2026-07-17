package com.trading.service;

import com.trading.model.BuyTransaction;
import com.trading.model.SellTransaction;
import com.trading.model.Stock;
import com.trading.model.Transaction;
import com.trading.model.User;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * High-level controller that ties together the Market, Users and Portfolios.
 * This is the main entry point for application logic (registration, login,
 * buying/selling stock, and reporting).
 */
public class TradingPlatform {

    private final Market market;
    private final Map<String, User> users;       // key = userId
    private final Map<String, Portfolio> portfolios; // key = userId

    public TradingPlatform() {
        this.market = new Market();
        this.users = new LinkedHashMap<>();
        this.portfolios = new LinkedHashMap<>();
    }

    public Market getMarket() {
        return market;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public Map<String, Portfolio> getPortfolios() {
        return portfolios;
    }

    public User registerUser(String username, double startingCash) {
        String userId = UUID.randomUUID().toString().substring(0, 8);
        User user = new User(userId, username, startingCash);
        users.put(userId, user);
        portfolios.put(userId, new Portfolio(user));
        return user;
    }

    /** Registers a user with a specific (pre-existing) id — used when loading from storage. */
    public User registerExistingUser(String userId, String username, double cashBalance) {
        User user = new User(userId, username, cashBalance);
        users.put(userId, user);
        portfolios.put(userId, new Portfolio(user));
        return user;
    }

    public User findUserByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    public Portfolio getPortfolio(User user) {
        return portfolios.get(user.getUserId());
    }

    /** Executes a buy order for the given user. Throws IllegalStateException/IllegalArgumentException on failure. */
    public Transaction buyStock(User user, String symbol, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        Stock stock = market.getStock(symbol); // throws if unknown symbol
        Transaction tx = new BuyTransaction(user.getUserId(), stock.getSymbol(), quantity, stock.getCurrentPrice());
        tx.execute(user);
        getPortfolio(user).addTransaction(tx);
        return tx;
    }

    /** Executes a sell order for the given user. Throws IllegalStateException/IllegalArgumentException on failure. */
    public Transaction sellStock(User user, String symbol, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");
        Stock stock = market.getStock(symbol); // throws if unknown symbol
        Transaction tx = new SellTransaction(user.getUserId(), stock.getSymbol(), quantity, stock.getCurrentPrice());
        tx.execute(user);
        getPortfolio(user).addTransaction(tx);
        return tx;
    }

    public void tickMarket() {
        market.simulateMarket();
    }

    public void displayMarket() {
        market.displayMarket();
    }
}
