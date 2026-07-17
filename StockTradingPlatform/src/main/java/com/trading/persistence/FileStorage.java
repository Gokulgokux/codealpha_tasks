package com.trading.persistence;

import com.trading.model.BuyTransaction;
import com.trading.model.Holding;
import com.trading.model.PortfolioSnapshot;
import com.trading.model.SellTransaction;
import com.trading.model.Transaction;
import com.trading.model.User;
import com.trading.service.Portfolio;
import com.trading.service.TradingPlatform;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

/**
 * Simple CSV-based implementation of {@link PersistenceManager}.
 * Stores data in four flat files inside a configurable data directory:
 * users.csv, holdings.csv, transactions.csv, snapshots.csv
 */
public class FileStorage implements PersistenceManager {

    private final Path dataDir;

    public FileStorage(String dataDirPath) {
        this.dataDir = Paths.get(dataDirPath);
    }

    private Path usersFile() { return dataDir.resolve("users.csv"); }
    private Path holdingsFile() { return dataDir.resolve("holdings.csv"); }
    private Path transactionsFile() { return dataDir.resolve("transactions.csv"); }
    private Path snapshotsFile() { return dataDir.resolve("snapshots.csv"); }

    @Override
    public void saveAll(TradingPlatform platform) throws IOException {
        Files.createDirectories(dataDir);
        saveUsers(platform);
        saveHoldings(platform);
        saveTransactions(platform);
        saveSnapshots(platform);
    }

    @Override
    public void loadAll(TradingPlatform platform) throws IOException {
        if (!Files.exists(dataDir)) return;
        loadUsers(platform);
        loadHoldings(platform);
        loadTransactions(platform);
        loadSnapshots(platform);
    }

    // ---------------------------------------------------------------- USERS

    private void saveUsers(TradingPlatform platform) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(usersFile())) {
            writer.write("userId,username,cashBalance");
            writer.newLine();
            for (User user : platform.getUsers().values()) {
                writer.write(String.join(",", user.getUserId(), user.getUsername(),
                        String.valueOf(user.getCashBalance())));
                writer.newLine();
            }
        }
    }

    private void loadUsers(TradingPlatform platform) throws IOException {
        Path file = usersFile();
        if (!Files.exists(file)) return;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                String userId = parts[0];
                String username = parts[1];
                double cashBalance = Double.parseDouble(parts[2]);
                platform.registerExistingUser(userId, username, cashBalance);
            }
        }
    }

    // ------------------------------------------------------------- HOLDINGS

    private void saveHoldings(TradingPlatform platform) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(holdingsFile())) {
            writer.write("userId,symbol,quantity,avgBuyPrice");
            writer.newLine();
            for (User user : platform.getUsers().values()) {
                for (Holding h : user.getHoldings().values()) {
                    writer.write(String.join(",", user.getUserId(), h.getStockSymbol(),
                            String.valueOf(h.getQuantity()), String.valueOf(h.getAvgBuyPrice())));
                    writer.newLine();
                }
            }
        }
    }

    private void loadHoldings(TradingPlatform platform) throws IOException {
        Path file = holdingsFile();
        if (!Files.exists(file)) return;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                String userId = parts[0];
                String symbol = parts[1];
                int quantity = Integer.parseInt(parts[2]);
                double avgBuyPrice = Double.parseDouble(parts[3]);
                User user = platform.getUsers().get(userId);
                if (user != null) {
                    user.getHoldings().put(symbol, new Holding(symbol, quantity, avgBuyPrice));
                }
            }
        }
    }

    // --------------------------------------------------------- TRANSACTIONS

    private void saveTransactions(TradingPlatform platform) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(transactionsFile())) {
            writer.write("userId,type,symbol,quantity,price,timestamp");
            writer.newLine();
            for (Portfolio portfolio : platform.getPortfolios().values()) {
                for (Transaction t : portfolio.getTransactionHistory()) {
                    writer.write(String.join(",", t.getUserId(), t.getType(), t.getStockSymbol(),
                            String.valueOf(t.getQuantity()), String.valueOf(t.getPrice()),
                            t.getTimestamp().toString()));
                    writer.newLine();
                }
            }
        }
    }

    private void loadTransactions(TradingPlatform platform) throws IOException {
        Path file = transactionsFile();
        if (!Files.exists(file)) return;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                String userId = parts[0];
                String type = parts[1];
                String symbol = parts[2];
                int quantity = Integer.parseInt(parts[3]);
                double price = Double.parseDouble(parts[4]);
                LocalDateTime timestamp = LocalDateTime.parse(parts[5]);

                Portfolio portfolio = findPortfolio(platform, userId);
                if (portfolio == null) continue;

                Transaction t = "BUY".equals(type)
                        ? new BuyTransaction(userId, symbol, quantity, price, timestamp)
                        : new SellTransaction(userId, symbol, quantity, price, timestamp);
                portfolio.addTransaction(t); // history only; do not re-execute against balances
            }
        }
    }

    // ----------------------------------------------------------- SNAPSHOTS

    private void saveSnapshots(TradingPlatform platform) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(snapshotsFile())) {
            writer.write("userId,timestamp,cashBalance,holdingsValue");
            writer.newLine();
            for (Portfolio portfolio : platform.getPortfolios().values()) {
                for (PortfolioSnapshot s : portfolio.getSnapshots()) {
                    writer.write(String.join(",", s.getUserId(), s.getTimestamp().toString(),
                            String.valueOf(s.getCashBalance()), String.valueOf(s.getHoldingsValue())));
                    writer.newLine();
                }
            }
        }
    }

    private void loadSnapshots(TradingPlatform platform) throws IOException {
        Path file = snapshotsFile();
        if (!Files.exists(file)) return;
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split(",", -1);
                String userId = parts[0];
                LocalDateTime timestamp = LocalDateTime.parse(parts[1]);
                double cashBalance = Double.parseDouble(parts[2]);
                double holdingsValue = Double.parseDouble(parts[3]);

                Portfolio portfolio = findPortfolio(platform, userId);
                if (portfolio == null) continue;
                portfolio.addSnapshot(new PortfolioSnapshot(userId, timestamp, cashBalance, holdingsValue));
            }
        }
    }

    private Portfolio findPortfolio(TradingPlatform platform, String userId) {
        return platform.getPortfolios().get(userId);
    }
}
