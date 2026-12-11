package com.kaylin.budget.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.Locale;

/**
 * Represents a single financial expense transaction.
 * Designed as an immutable-style domain entity with validation in the constructor.
 */
public class Transaction {
    private final String id;
    private final String category;
    private final double amount;
    private final LocalDate date;
    private final String description;

    public Transaction(String category, double amount, LocalDate date, String description) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Transaction date cannot be null.");
        }

        // Generate a short unique identifier for easy CLI lookup and deletion
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.category = category.trim().toUpperCase();
        this.amount = amount;
        this.date = date;
        this.description = (description == null) ? "" : description.trim();
    }

    // Constructor used when loading existing records from CSV storage
    public Transaction(String id, String category, double amount, LocalDate date, String description) {
        this.id = Objects.requireNonNull(id, "ID cannot be null");
        this.category = category.trim().toUpperCase();
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }

    /**
     * Serializes the transaction into a safe CSV row.
     */
    public String toCsvRow() {
        String sanitizedDesc = description.replace(",", ";");
        return String.join(
                ",",
                id,
                category,
                String.format(Locale.ROOT, "%.2f", amount),
                date.toString(),
                sanitizedDesc
        );
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %-12s | R %8.2f | %s",
                id, date, category, amount, description);
    }
}