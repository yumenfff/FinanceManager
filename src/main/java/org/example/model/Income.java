package org.example.model;

public class Income extends Transaction {
    // Конструктор для Jackson
    public Income() {}

    public Income(String id, String category, double amount) {
        super(id, category, amount);
    }

    public Income(String id, String category, double amount, String counterparty) {
        super(id, category, amount, counterparty);
    }

    // Тип транзакции
    @Override
    public String getType() {
        return "INCOME";
    }
}
