# Personal Expense & Budget Tracker (Java)

A clean, modular Java Maven console application for tracking personal expenses, managing monthly category spending limits, and persisting financial records to CSV storage with locale-safe formatting and automated unit tests.

## Key Features

* **Expense Tracking & Validation:** Record transactions with category normalization, positive-amount enforcement, date validation, and auto-generated short unique IDs (`UUID`).
* **Monthly Category Budgets:** Configure monthly spending limits per category and compute real-time remaining balances (`YearMonth` grouping).
* **Locale-Independent CSV Persistence:** Serializes and reloads transactions using `Locale.ROOT` decimal formatting to guarantee consistent parsing across regional system locales.
* **Layered Architecture:** Separates domain modeling (`Transaction`), business logic & storage (`BudgetService`), and user interaction (`Main`).
* **Automated Verification:** Includes a self-contained assertion test suite (`BudgetServiceTest`) verifying budget arithmetic, input validation edge cases, and file round-trip persistence.

## Tech Stack

* **Language:** Java (JDK 17+)
* **Build Tool:** Apache Maven
* **Core APIs:** `java.time` (`LocalDate`, `YearMonth`), `java.nio.file`, `java.util.stream`

## Project Structure

```text
expense-budget-tracker-java/
├── pom.xml
└── src/
    └── main/
        └── java/
            ├── com/kaylin/budget/
            │   ├── model/
            │   │   └── Transaction.java
            │   ├── service/
            │   │   └── BudgetService.java
            │   └── Main.java
            └── test/
                └── BudgetServiceTest.java
```

## How to Run

### Using Apache NetBeans
1. Open the project folder in **Apache NetBeans**.
2. To run the automated test suite:
   * Enable assertions (`-ea`) in **Project Properties > Run > VM Options**.
   * Right-click `BudgetServiceTest.java` and select **Run File** (`Shift+F6`).
3. To launch the interactive application:
   * Right-click `Main.java` and select **Run File** (`Shift+F6`).

### Using the Command Line (Maven / JDK)
```bash
# Compile all source and test classes
mvn compile

# Run the automated test suite with assertions enabled
java -ea -cp target/classes test.BudgetServiceTest

# Run the interactive CLI application
java -cp target/classes com.kaylin.budget.Main
```

## Sample Output

```text
=== Personal Expense & Budget Tracker ===

1. Add Expense | 2. Set Category Budget | 3. Monthly Summary | 4. View All | 5. Delete | 0. Exit
Select option: 2
Category: GROCERIES
Monthly Limit (R): 2500
Limit set: GROCERIES -> R 2500.00

1. Add Expense | 2. Set Category Budget | 3. Monthly Summary | 4. View All | 5. Delete | 0. Exit
Select option: 1
Category (e.g. GROCERIES, TRANSPORT): groceries
Amount (R): 850.50
Date (YYYY-MM-DD, blank for today): 2026-12-11
Description: Weekly groceries
Saved: [a1b2c3d4] 2026-12-11 | GROCERIES    | R   850.50 | Weekly groceries

1. Add Expense | 2. Set Category Budget | 3. Monthly Summary | 4. View All | 5. Delete | 0. Exit
Select option: 3

--- Spending Summary (2026-12) ---
GROCERIES       | Spent: R   850.50 | Remaining Budget: R  1649.50
```
