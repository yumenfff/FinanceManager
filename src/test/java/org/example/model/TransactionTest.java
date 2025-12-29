package org.example.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class TransactionTest {

    @Test
    void testIncomeType() {
        Income income = new Income("1", "Salary", 1000.0);
        assertEquals("INCOME", income.getType());
    }

    @Test
    void testExpenseType() {
        Expense expense = new Expense("1", "Food", 200.0);
        assertEquals("EXPENSE", expense.getType());
    }

    @Test
    void testBudgetRemaining() {
        Budget budget = new Budget(1000.0);
        budget.addExpense(300.0);
        assertEquals(700.0, budget.getRemaining(), 0.01);
    }

    @Test
    void testBudgetOverLimitFlag() {
        Budget budget = new Budget(100.0);
        budget.addExpense(150.0);
        assertTrue(budget.isOverBudget());
    }
}
