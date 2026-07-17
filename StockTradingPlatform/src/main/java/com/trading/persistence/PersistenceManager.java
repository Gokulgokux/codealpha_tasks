package com.trading.persistence;

import com.trading.service.TradingPlatform;

/**
 * Abstraction over how platform data (users, holdings, transactions, snapshots)
 * is persisted. Allows swapping the storage mechanism (file-based, database, etc.)
 * without changing the rest of the application (polymorphism / dependency inversion).
 */
public interface PersistenceManager {

    /** Persists all users, their holdings, transaction history, and snapshots. */
    void saveAll(TradingPlatform platform) throws Exception;

    /** Loads previously persisted data into the given (typically empty) platform. */
    void loadAll(TradingPlatform platform) throws Exception;
}
