package org.example.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.nio.file.Path;
import org.example.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class FinanceServiceTest {

    @TempDir static Path tempDir;

    private FinanceService financeService;
    private UserService userService;
    private User currentUser;

    @BeforeEach
    void setUp() {
        System.setProperty("user.dir", tempDir.toAbsolutePath().toString());
        userService = new UserService();
        financeService = new FinanceService(userService);
        userService.register("testuser", "pass");
        userService.login("testuser", "pass");
        currentUser = userService.getCurrentUser();
    }

    @AfterEach
    void tearDown() {
        File file = new File("data.json");
        if (file.exists() && !file.delete()) {
            System.err.println("Не удалось удалить data.json");
        }
    }

    @Test
    void testAddIncome() {
        financeService.addIncome(currentUser, "Salary", 10000.0);
        assertEquals(10000.0, financeService.getTotalIncome(currentUser), 0.01);
    }

    @Test
    void testAddExpense() {
        financeService.addExpense(currentUser, "Food", 500.0);
        assertEquals(500.0, financeService.getTotalExpense(currentUser), 0.01);
    }

    @Test
    void testSetBudget() {
        financeService.setBudget(currentUser, "Food", 1000.0);
        financeService.addExpense(currentUser, "Food", 300.0);
        assertFalse(financeService.isOverBudget(currentUser, "Food"));
    }

    @Test
    void testBudgetOverLimit() {
        financeService.setBudget(currentUser, "Entertainment", 200.0);
        financeService.addExpense(currentUser, "Entertainment", 250.0);
        assertTrue(financeService.isOverBudget(currentUser, "Entertainment"));
    }

    @Test
    void testNegativeBalance() {
        financeService.addIncome(currentUser, "Job", 1000.0);
        financeService.addExpense(currentUser, "Rent", 1500.0);
        assertTrue(financeService.hasNegativeBalance(currentUser));
    }

    @Test
    void testDeleteTransaction() {
        financeService.addIncome(currentUser, "Bonus", 500.0);
        String id = currentUser.getWallet().getTransactions().get(0).getId();
        financeService.deleteTransaction(currentUser, id);
        assertEquals(0, financeService.getTotalIncome(currentUser), 0.01);
    }

    @Test
    void testUpdateTransaction() {
        financeService.addExpense(currentUser, "OldCat", 100.0);
        String id = currentUser.getWallet().getTransactions().get(0).getId();
        financeService.updateTransaction(currentUser, id, "NewCat", 200.0);
        assertEquals(200.0, financeService.getTotalExpense(currentUser), 0.01);
        assertEquals("NewCat", currentUser.getWallet().getTransactions().get(0).getCategory());
    }

    @Test
    void testTransferBetweenUsers() {
        userService.register("receiver", "pass");
        financeService.addIncome(currentUser, "Salary", 2000.0);
        financeService.transfer(currentUser, "receiver", 500.0);

        assertEquals(500.0, financeService.getTotalExpense(currentUser), 0.01);

        User receiver = userService.findUserByLogin("receiver");
        assertEquals(500.0, financeService.getTotalIncome(receiver), 0.01);
    }
}
