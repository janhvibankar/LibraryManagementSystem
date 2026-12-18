package com.library;

import com.library.gui.ReturnBookForm;
import com.library.gui.components.ComboItem;
import com.library.gui.components.NonEditableTableModel;
import com.library.models.Book;
import com.library.util.PasswordUtil;
import com.library.util.ValidationUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java unit test suite covering utilities, models, UI components, and fine calculations
 * without requiring a live database connection.
 */
public class UnitTestRunner {

    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            failures.add(name);
            System.err.println("[FAIL] " + name);
        }
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        boolean eq = (expected == null && actual == null) || (expected != null && expected.equals(actual));
        if (eq) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            failures.add(name + " (expected=" + expected + ", actual=" + actual + ")");
            System.err.println("[FAIL] " + name + " -> expected=" + expected + ", actual=" + actual);
        }
    }

    public static void main(String[] args) {
        testPasswordHashing();
        testValidationUtil();
        testComboItemAndTableModel();
        testBookAndFineCalculations();

        System.out.println();
        System.out.println("Unit Test Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.err.println("Failed tests: " + failures);
            System.exit(1);
        }
    }

    private static void testPasswordHashing() {
        String hash1 = PasswordUtil.hashPassword("Secret123!");
        String hash2 = PasswordUtil.hashPassword("Secret123!");

        assertTrue("PasswordUtil produces pbkdf2 prefix", PasswordUtil.isHashed(hash1));
        assertTrue("PasswordUtil uses unique random salts", !hash1.equals(hash2));
        assertTrue("PasswordUtil verifies correct password", PasswordUtil.verifyPassword("Secret123!", hash1));
        assertTrue("PasswordUtil rejects wrong password", !PasswordUtil.verifyPassword("WrongPass", hash1));
        assertTrue("PasswordUtil supports legacy plaintext check", PasswordUtil.verifyPassword("legacy123", "legacy123"));
        assertTrue("PasswordUtil rejects wrong legacy plaintext", !PasswordUtil.verifyPassword("other", "legacy123"));
    }

    private static void testValidationUtil() {
        assertTrue("Blank detection on whitespace", ValidationUtil.isBlank("   "));
        assertTrue("Blank detection on null", ValidationUtil.isBlank(null));
        assertTrue("Non-blank string check", !ValidationUtil.isBlank("Clean Code"));

        assertTrue("Valid email accepted", ValidationUtil.isValidEmail("student@university.edu"));
        assertTrue("Empty optional email accepted", ValidationUtil.isValidEmail(""));
        assertTrue("Malformed email rejected", !ValidationUtil.isValidEmail("not-an-email"));

        assertEquals("Positive integer parsed", 12, ValidationUtil.parsePositiveInt(" 12 "));
        assertEquals("Zero rejected as positive int", null, ValidationUtil.parsePositiveInt("0"));
        assertEquals("Negative rejected as positive int", null, ValidationUtil.parsePositiveInt("-5"));
        assertEquals("Non-numeric rejected", null, ValidationUtil.parsePositiveInt("abc"));

        assertEquals("Valid ISO date parsed", LocalDate.of(2026, 12, 17), ValidationUtil.parseIsoDate("2026-12-17"));
        assertEquals("Invalid date rejected", null, ValidationUtil.parseIsoDate("17-12-2026"));
    }

    private static void testComboItemAndTableModel() {
        ComboItem itemA = new ComboItem(10, "Java Basics");
        ComboItem itemB = new ComboItem(20, "Java Basics");
        assertTrue("ComboItems with duplicate labels keep distinct IDs", itemA.getId() != itemB.getId());
        assertEquals("ComboItem toString returns label", "Java Basics", itemA.toString());

        NonEditableTableModel model = new NonEditableTableModel(new Object[]{"ID", "Name"}, 1);
        assertTrue("NonEditableTableModel blocks cell editing", !model.isCellEditable(0, 0));
        assertTrue("NonEditableTableModel blocks all columns", !model.isCellEditable(0, 1));
    }

    private static void testBookAndFineCalculations() {
        Book newBook = new Book("Domain-Driven Design", 1, 1, 1, "Software Design", 560, "1st", "978-0321125217", 4);
        assertEquals("New book availableCopies matches quantity", 4, newBook.getAvailableCopies());

        LocalDate today = LocalDate.now();
        assertEquals("On-time return has 0 overdue days", 0L, ReturnBookForm.calculateDaysOverdue(today));
        assertEquals("Future due date has 0 overdue days", 0L, ReturnBookForm.calculateDaysOverdue(today.plusDays(5)));
        assertEquals("Overdue by 4 days", 4L, ReturnBookForm.calculateDaysOverdue(today.minusDays(4)));
        assertEquals("Fine for 4 days at $5/day", 20.0, ReturnBookForm.calculateFine(4));
        assertEquals("Fine for negative days clamped to 0", 0.0, ReturnBookForm.calculateFine(-2));
    }
}
