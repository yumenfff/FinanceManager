package org.example.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Wallet {
    private String userId;
    private List<Transaction> transactions;
    private Map<String, Budget> budgets;

    // Конструктор для Jackson
    public Wallet() {
        this.transactions = new ArrayList<>();
        this.budgets = new HashMap<>();
    }

    // Основной конструктор
    public Wallet(String userId, List<Transaction> transactions, Map<String, Budget> budgets) {
        this.userId = userId;
        this.transactions = transactions;
        this.budgets = budgets;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public Map<String, Budget> getBudgets() {
        return budgets;
    }

    public void setBudgets(Map<String, Budget> budgets) {
        this.budgets = budgets;
    }
}
