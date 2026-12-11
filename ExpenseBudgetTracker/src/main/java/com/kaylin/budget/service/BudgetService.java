package com.kaylin.budget.service;

import com.kaylin.budget.model.Transaction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles business rules, category budget tracking, reporting, and file persistence.
 */
public class BudgetService {
    private final List<Transaction> transactions = new ArrayList<>();
    private final Map<String, Double> monthlyLimits = new HashMap<>();
    private final Path storagePath;

    public BudgetService(Path storagePath) {
        this.storagePath = storagePath;
    }

    /**
     * Sets a monthly spending limit for a specific category.
     */
    public void setCategoryLimit(String category, double limit) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be blank.");
        }
        if (limit < 0) {
            throw new IllegalArgumentException("Budget limit cannot be negative.");
        }
        monthlyLimits.put(category.trim().toUpperCase(), limit);
    }

    /**
     * Adds a validated transaction and persists the updated state.
     */
    public Transaction addTransaction(String category, double amount, LocalDate date, String description) {
        Transaction tx = new Transaction(category, amount, date, description);
        transactions.add(tx);
        return tx;
    }

    /**
     * Removes a transaction by its ID. Returns true if found and deleted.
     */
    public boolean deleteTransaction(String id) {
        return transactions.removeIf(tx -> tx.getId().equalsIgnoreCase(id.trim()));
    }

    /**
     * Returns all transactions filtered by a specific category.
     */
    public List<Transaction> getByCategory(String category) {
        String normalized = category.trim().toUpperCase();
        return transactions.stream()
                .filter(tx -> tx.getCategory().equals(normalized))
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Calculates total spending per category for a given YearMonth (e.g., 2026-12).
     */
    public Map<String, Double> getMonthlySpendByCategory(YearMonth month) {
        return transactions.stream()
                .filter(tx -> YearMonth.from(tx.getDate()).equals(month))
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    /**
     * Calculates remaining budget for a category in a given month.
     * Negative values indicate overspending.
     */
    public double getRemainingBudget(String category, YearMonth month) {
        String normalized = category.trim().toUpperCase();
        double limit = monthlyLimits.getOrDefault(normalized, 0.0);
        double spent = getMonthlySpendByCategory(month).getOrDefault(normalized, 0.0);
        return limit - spent;
    }

    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /**
     * Saves all current transactions to a CSV file.
     */
    public void saveToCsv() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,category,amount,date,description");
        for (Transaction tx : transactions) {
            lines.add(tx.toCsvRow());
        }
        Files.write(storagePath, lines);
    }

    /**
     * Loads transactions from CSV if the storage file already exists.
     */
    public void loadFromCsv() throws IOException {
        if (!Files.exists(storagePath)) {
            return;
        }
        transactions.clear();
        List<String> lines = Files.readAllLines(storagePath);
        for (int i = 1; i < lines.size(); i++) { // Skip header row
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(",", 5);
            if (parts.length == 5) {
                transactions.add(new Transaction(
                        parts[0],
                        parts[1],
                        Double.parseDouble(parts[2]),
                        LocalDate.parse(parts[3]),
                        parts[4]
                ));
            }
        }
    }
}
