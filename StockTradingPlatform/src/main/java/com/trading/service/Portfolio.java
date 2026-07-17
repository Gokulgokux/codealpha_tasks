package com.trading.service;

import com.trading.model.Holding;
import com.trading.model.PortfolioSnapshot;
import com.trading.model.Stock;
import com.trading.model.Transaction;
import com.trading.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Provides valuation and reporting logic for a user's portfolio.
 * Holds that user's transaction history and performance snapshots.
 */
public class Portfolio {

    private final User owner;
    private final List<Transaction> transactionHistory;
    private final List<PortfolioSnapshot> snapshots;

    public Portfolio(User owner) {
        this.owner = owner;
        this.transactionHistory = new ArrayList<>();
        this.snapshots = new ArrayList<>();
    }

    public User getOwner() {
        return owner;
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public List<PortfolioSnapshot> getSnapshots() {
        return snapshots;
    }

    public void addTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

    public void addSnapshot(PortfolioSnapshot snapshot) {
        snapshots.add(snapshot);
    }

    public double getHoldingsValue(Market market) {
        double total = 0;
        for (Holding holding : owner.getHoldings().values()) {
            if (market.hasStock(holding.getStockSymbol())) {
                Stock stock = market.getStock(holding.getStockSymbol());
                total += holding.getMarketValue(stock.getCurrentPrice());
            }
        }
        return total;
    }

    public double getTotalValue(Market market) {
        return owner.getCashBalance() + getHoldingsValue(market);
    }

    public double getTotalProfitLoss(Market market) {
        double total = 0;
        for (Holding holding : owner.getHoldings().values()) {
            if (market.hasStock(holding.getStockSymbol())) {
                Stock stock = market.getStock(holding.getStockSymbol());
                total += holding.getProfitLoss(stock.getCurrentPrice());
            }
        }
        return total;
    }

    public PortfolioSnapshot recordSnapshot(Market market) {
        PortfolioSnapshot snapshot = new PortfolioSnapshot(owner.getUserId(), owner.getCashBalance(), getHoldingsValue(market));
        snapshots.add(snapshot);
        return snapshot;
    }

    public void display(Market market) {
        System.out.println("\n=================== PORTFOLIO: " + owner.getUsername() + " ===================");
        System.out.printf("Cash Balance: $%.2f%n", owner.getCashBalance());
        Map<String, Holding> holdings = owner.getHoldings();
        if (holdings.isEmpty()) {
            System.out.println("No current holdings.");
        } else {
            System.out.printf("%n%-6s %8s %12s %12s %12s %12s%n",
                    "SYM", "QTY", "AVG COST", "PRICE", "VALUE", "P/L");
            System.out.println("------------------------------------------------------------------");
            for (Holding h : holdings.values()) {
                double price = market.hasStock(h.getStockSymbol())
                        ? market.getStock(h.getStockSymbol()).getCurrentPrice() : 0;
                System.out.printf("%-6s %8d %12.2f %12.2f %12.2f %12.2f%n",
                        h.getStockSymbol(), h.getQuantity(), h.getAvgBuyPrice(), price,
                        h.getMarketValue(price), h.getProfitLoss(price));
            }
        }
        System.out.printf("%nHoldings Value: $%.2f%n", getHoldingsValue(market));
        System.out.printf("Total Portfolio Value: $%.2f%n", getTotalValue(market));
        System.out.printf("Total Unrealized P/L: $%.2f%n", getTotalProfitLoss(market));
        System.out.println("====================================================================");
    }

    public void displayTransactionHistory() {
        System.out.println("\n--- Transaction History: " + owner.getUsername() + " ---");
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : transactionHistory) {
            System.out.println(t);
        }
    }

    public void displayPerformanceHistory() {
        System.out.println("\n--- Performance History: " + owner.getUsername() + " ---");
        if (snapshots.isEmpty()) {
            System.out.println("No performance snapshots recorded yet.");
            return;
        }
        double first = snapshots.get(0).getTotalValue();
        for (PortfolioSnapshot s : snapshots) {
            double changeFromStart = s.getTotalValue() - first;
            System.out.printf("%s | Change from first snapshot: $%.2f%n", s, changeFromStart);
        }
    }
}
