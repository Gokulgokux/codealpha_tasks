# Stock Trading Platform (Java)

A console-based stock trading simulation built with Java and Object-Oriented Programming
principles. Users can register, view simulated market data, buy/sell stocks, and track
portfolio performance over time. Data is persisted to CSV files so state survives between runs.

## Features
- Simulated market with 8 default stocks and random-walk price updates
- User registration/login with cash balance
- Buy / sell stock with validation (insufficient funds / insufficient shares)
- Portfolio view: holdings, average cost, market value, unrealized profit/loss
- Transaction history log (timestamped)
- Portfolio performance snapshots over time
- File-based persistence (CSV) — auto-loads on start, saves on exit/logout

## Project Structure
```
src/main/java/com/trading/
├── model/
│   ├── Stock.java
│   ├── User.java
│   ├── Holding.java
│   ├── Transaction.java        (abstract)
│   ├── BuyTransaction.java
│   ├── SellTransaction.java
│   └── PortfolioSnapshot.java
├── service/
│   ├── Market.java
│   ├── Portfolio.java
│   └── TradingPlatform.java    (main controller)
├── persistence/
│   ├── PersistenceManager.java (interface)
│   └── FileStorage.java        (CSV implementation)
└── ui/
    └── Main.java                (console entry point)
```

## OOP Concepts Demonstrated
- **Encapsulation** — private fields with controlled access in `Stock`, `User`, `Holding`
- **Inheritance** — `BuyTransaction` / `SellTransaction` extend abstract `Transaction`
- **Polymorphism** — `Transaction.execute()` behaves differently per subclass;
  `PersistenceManager` is an interface that could have multiple implementations (e.g. a database)
- **Abstraction** — `TradingPlatform` exposes simple high-level operations
  (`buyStock`, `sellStock`, `registerUser`) that hide internal bookkeeping

## Requirements
- Java 17+ (JDK, not just JRE — you need `javac`)
- No build tools required — plain `javac`/`java` only.

## Build & Run

Using the provided scripts (recommended):
```bash
./build.sh   # compiles everything into ./out
./run.sh     # runs the app (builds automatically if needed)
```

Or manually, from the project root:
```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out com.trading.ui.Main
```

On Windows (PowerShell/CMD), replace the `find` command with an explicit file list, e.g.:
```bat
mkdir out
javac -d out src\main\java\com\trading\model\*.java src\main\java\com\trading\service\*.java src\main\java\com\trading\persistence\*.java src\main\java\com\trading\ui\*.java
java -cp out com.trading.ui.Main
```

## Usage
1. Choose **Register** and create a username with a starting cash balance.
2. Choose **Login** with that username.
3. From the menu:
   - View market data
   - Buy / sell stock by symbol and quantity
   - View portfolio (holdings, value, P/L)
   - View transaction history
   - Simulate a market tick to move prices
   - Record a portfolio snapshot to track performance over time
   - Logout (saves data) or Exit from the main menu

Data is stored in the `data/` folder as CSV files: `users.csv`, `holdings.csv`,
`transactions.csv`, `snapshots.csv`.

## Extending the Project
- Swap `FileStorage` for a `DatabaseStorage` implementation of `PersistenceManager` (e.g. SQLite via JDBC)
  without touching any other class.
- Add a JavaFX/Swing GUI on top of `TradingPlatform` — the service layer is UI-agnostic.
- Replace the random-walk `Stock.updatePrice()` with a call to a real market data API.
