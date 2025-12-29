package org.example.model;

public class Expense extends Transaction {

    // Конструктор для Jackson
    public Expense() {}

    public Expense(String id, String category, double amount) {
        super(id, category, amount);
    }

    public Expense(String id, String category, double amount, String counterparty) {
        super(id, category, amount, counterparty);
    }

    // Тип транзакции
    @Override
    public String getType() {
        return "EXPENSE";
    }
}
