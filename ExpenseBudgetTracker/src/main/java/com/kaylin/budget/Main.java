package com.kaylin.budget;

import com.kaylin.budget.model.Transaction;
import com.kaylin.budget.service.BudgetService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;
import java.util.Scanner;

/**
 * Console interface for the Personal Expense & Budget Tracker.
 */
public class Main {
    public static void main(String[] args) {
        BudgetService service = new BudgetService(Path.of("transactions.csv"));
        try {
            service.loadFromCsv();
        } catch (Exception e) {
            System.out.println("Warning: Could not load previous data (" + e.getMessage() + ")");
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=== Personal Expense & Budget Tracker ===");

        while (running) {
            System.out.println("\n1. Add Expense | 2. Set Category Budget | 3. Monthly Summary | 4. View All | 5. Delete | 0. Exit");
            System.out.print("Select option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Category (e.g. GROCERIES, TRANSPORT): ");
                        String cat = scanner.nextLine();
                        System.out.print("Amount (R): ");
                        double amt = Double.parseDouble(scanner.nextLine());
                        System.out.print("Date (YYYY-MM-DD, blank for today): ");
                        String dateInput = scanner.nextLine().trim();
                        LocalDate date = dateInput.isEmpty() ? LocalDate.now() : LocalDate.parse(dateInput);
                        System.out.print("Description: ");
                        String desc = scanner.nextLine();

                        Transaction created = service.addTransaction(cat, amt, date, desc);
                        service.saveToCsv();
                        System.out.println("Saved: " + created);
                    }
                    case "2" -> {
                        System.out.print("Category: ");
                        String cat = scanner.nextLine();
                        System.out.print("Monthly Limit (R): ");
                        double limit = Double.parseDouble(scanner.nextLine());
                        service.setCategoryLimit(cat, limit);
                        System.out.printf("Limit set: %s -> R %.2f%n", cat.toUpperCase(), limit);
                    }
                    case "3" -> {
                        YearMonth current = YearMonth.now();
                        Map<String, Double> summary = service.getMonthlySpendByCategory(current);
                        System.out.println("\n--- Spending Summary (" + current + ") ---");
                        if (summary.isEmpty()) {
                            System.out.println("No expenses recorded this month.");
                        } else {
                            summary.forEach((cat, total) -> {
                                double remaining = service.getRemainingBudget(cat, current);
                                System.out.printf("%-15s | Spent: R %8.2f | Remaining Budget: R %8.2f%n",
                                        cat, total, remaining);
                            });
                        }
                    }
                    case "4" -> service.getAllTransactions().forEach(System.out::println);
                    case "5" -> {
                        System.out.print("Enter Transaction ID to delete: ");
                        String id = scanner.nextLine();
                        if (service.deleteTransaction(id)) {
                            service.saveToCsv();
                            System.out.println("Transaction deleted.");
                        } else {
                            System.out.println("ID not found.");
                        }
                    }
                    case "0" -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}