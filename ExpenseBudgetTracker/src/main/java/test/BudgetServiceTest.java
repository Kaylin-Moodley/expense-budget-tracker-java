package test;

import com.kaylin.budget.service.BudgetService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Lightweight unit test suite verifying validation, budget calculations, and CSV persistence.
 * Run with: java -ea test.BudgetServiceTest
 */
public class BudgetServiceTest {
    public static void main(String[] args) throws Exception {
        testBudgetCalculations();
        testValidationRules();
        testCsvPersistence();
        System.out.println("ALL BUDGET SERVICE TESTS PASSED.");
    }

    private static void testBudgetCalculations() {
        BudgetService service = new BudgetService(Path.of("test_temp.csv"));
        YearMonth month = YearMonth.of(2026, 12);

        service.setCategoryLimit("GROCERIES", 2500.00);
        service.addTransaction("groceries", 850.50, LocalDate.of(2026, 12, 5), "Checkers");
        service.addTransaction("Groceries", 400.00, LocalDate.of(2026, 12, 10), "Pick n Pay");

        double remaining = service.getRemainingBudget("GROCERIES", month);
        assert Math.abs(remaining - 1249.50) < 0.001 : "Expected 1249.50 remaining, got " + remaining;
    }

    private static void testValidationRules() {
        BudgetService service = new BudgetService(Path.of("test_temp.csv"));
        boolean threw = false;
        try {
            service.addTransaction("FOOD", -50.0, LocalDate.now(), "Invalid negative");
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        assert threw : "Expected IllegalArgumentException for negative amount";
    }

    private static void testCsvPersistence() throws Exception {
        Path tempFile = Files.createTempFile("budget_test", ".csv");
        try {
            BudgetService writer = new BudgetService(tempFile);
            writer.addTransaction("TRANSPORT", 120.00, LocalDate.of(2026, 12, 11), "Bolt trip");
            writer.saveToCsv();

            BudgetService reader = new BudgetService(tempFile);
            reader.loadFromCsv();
            assert reader.getAllTransactions().size() == 1 : "Expected 1 loaded transaction";
            assert reader.getAllTransactions().get(0).getCategory().equals("TRANSPORT");
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
    
}
