package org.example.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Budget {
    // Значение для "безлимитного" бюджета
    public static final double INFINITE = Double.MAX_VALUE;

    private double limit;
    private double spent;

    // Конструктор для Jackson
    public Budget() {}

    // Основной конструктор
    public Budget(double limit) {
        this.limit = limit;
        this.spent = 0.0;
    }

    // Возвращает установленный лимит
    public double getLimit() {
        return limit;
    }

    // Возвращает потраченную сумму
    public double getSpent() {
        return spent;
    }

    // Устанавливает потраченную сумму
    public void setSpent(double spent) {
        this.spent = spent;
    }

    // Остаток бюджета
    @JsonIgnore
    public double getRemaining() {
        return limit - spent;
    }

    // Увеличивает потраченную сумму
    public void addExpense(double amount) {
        this.spent += amount;
    }

    // Превышен ли бюджет
    @JsonIgnore
    public boolean isOverBudget() {
        return spent > limit;
    }
}
