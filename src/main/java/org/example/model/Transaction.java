package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.time.LocalDateTime;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Income.class, name = "INCOME"),
    @JsonSubTypes.Type(value = Expense.class, name = "EXPENSE")
})
public abstract class Transaction {
    protected String id;
    protected String category;
    protected double amount;
    protected LocalDateTime timestamp;
    protected String counterparty;

    // Конструктор для Jackson
    public Transaction() {}

    public Transaction(String id, String category, double amount) {
        this(id, category, amount, null, null);
    }

    public Transaction(String id, String category, double amount, String counterparty) {
        this(id, category, amount, counterparty, null);
    }

    // Основной конструктор
    public Transaction(
            String id,
            String category,
            double amount,
            String counterparty,
            LocalDateTime timestamp) {
        this.id = id;
        this.category = category;
        this.amount = amount;
        this.counterparty = counterparty;
        this.timestamp = (timestamp != null) ? timestamp : LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getCounterparty() {
        return counterparty;
    }

    public void setCounterparty(String counterparty) {
        this.counterparty = counterparty;
    }

    // Тип транзакции
    @JsonIgnore
    public abstract String getType();
}
