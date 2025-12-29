package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import org.example.model.*;

// Бизнес-логика

public class FinanceService {

    private final UserService userService;

    public FinanceService(UserService userService) {
        this.userService = userService;
    }

    // Добавление транзакций

    public void addIncome(User user, String category, double amount) {
        validateUser(user);
        validateCategory(category);
        validateAmount(amount);

        user.getWallet().getTransactions().add(new Income(generateId(), category.trim(), amount));

        userService.saveAll();
    }

    public void addExpense(User user, String category, double amount) {
        validateUser(user);
        validateCategory(category);
        validateAmount(amount);

        user.getWallet().getTransactions().add(new Expense(generateId(), category.trim(), amount));

        applyExpenseToBudget(user, category.trim(), amount);
        userService.saveAll();
    }

    // Бюджеты

    public void setBudget(User user, String category, double limit) {
        validateUser(user);
        validateCategory(category);

        if (limit < 0) {
            throw new IllegalArgumentException("Лимит не может быть отрицательным");
        }

        user.getWallet().getBudgets().put(category.trim(), new Budget(limit));
        recalculateBudgets(user);
        userService.saveAll();
    }

    public void deleteBudget(User user, String category) {
        validateUser(user);
        user.getWallet().getBudgets().put(category, new Budget(Budget.INFINITE));
        userService.saveAll();
    }

    public boolean isOverBudget(User user, String category) {
        Budget budget = user.getWallet().getBudgets().get(category);
        return budget != null && budget.isOverBudget();
    }

    public Map<String, Budget> getCurrentBudgets(User user) {
        return new HashMap<>(user.getWallet().getBudgets());
    }

    // Изменение транзакций

    public void deleteTransaction(User user, String transactionId) {
        validateUser(user);

        Transaction target = findTransaction(user, transactionId);

        if ("Перевод".equals(target.getCategory())) {
            throw new IllegalArgumentException("Нельзя удалять перевод");
        }

        user.getWallet().getTransactions().removeIf(t -> t.getId().equals(transactionId));
        recalculateBudgets(user);
        userService.saveAll();
    }

    public void updateTransaction(User user, String id, String newCategory, Double newAmount) {
        validateUser(user);

        Transaction tx = findTransaction(user, id);

        if ("Перевод".equals(tx.getCategory())) {
            throw new IllegalArgumentException("Нельзя изменять перевод");
        }

        if (newCategory != null && !newCategory.isBlank()) {
            tx.setCategory(newCategory.trim());
        }

        if (newAmount != null) {
            validateAmount(newAmount);
            tx.setAmount(newAmount);
        }

        if (tx instanceof Expense) {
            recalculateBudgets(user);
        }

        userService.saveAll();
    }

    public boolean deleteCategory(User user, String category) {
        validateUser(user);

        boolean removedTransactions =
                user.getWallet().getTransactions().removeIf(t -> t.getCategory().equals(category));

        boolean removedBudget = user.getWallet().getBudgets().remove(category) != null;

        if (removedTransactions || removedBudget) {
            userService.saveAll();
            return true;
        }
        return false;
    }

    // Статистика

    public Map<String, Double> getIncomeByCategory(User user) {
        return user.getWallet().getTransactions().stream()
                .filter(t -> t instanceof Income)
                .collect(
                        Collectors.groupingBy(
                                Transaction::getCategory,
                                Collectors.summingDouble(Transaction::getAmount)));
    }

    public Map<String, Double> getExpenseByCategory(User user) {
        return user.getWallet().getTransactions().stream()
                .filter(t -> t instanceof Expense)
                .collect(
                        Collectors.groupingBy(
                                Transaction::getCategory,
                                Collectors.summingDouble(Transaction::getAmount)));
    }

    public double getTotalIncome(User user) {
        return getIncomeByCategory(user).values().stream().mapToDouble(Double::doubleValue).sum();
    }

    public double getTotalExpense(User user) {
        return getExpenseByCategory(user).values().stream().mapToDouble(Double::doubleValue).sum();
    }

    public boolean hasNegativeBalance(User user) {
        return getTotalExpense(user) > getTotalIncome(user);
    }

    // Переводы

    public void transfer(User sender, String recipientLogin, double amount) {
        validateUser(sender);
        validateAmount(amount);

        if (sender.getLogin().equals(recipientLogin)) {
            throw new IllegalArgumentException("Нельзя перевести самому себе");
        }

        User recipient = userService.findUserByLogin(recipientLogin);
        if (recipient == null) {
            throw new IllegalArgumentException("Получатель не найден");
        }

        if (getTotalIncome(sender) - getTotalExpense(sender) < amount) {
            throw new IllegalStateException("Недостаточно средств");
        }

        sender.getWallet()
                .getTransactions()
                .add(new Expense(generateId(), "Перевод", amount, recipientLogin));

        recipient
                .getWallet()
                .getTransactions()
                .add(new Income(generateId(), "Перевод", amount, sender.getLogin()));

        userService.saveAll();
    }

    // Импорт / Экспорт

    public void exportStatsToFile(User user, String filename) {
        ObjectMapper mapper = baseMapper();

        ExportData data = new ExportData();
        data.user = user.getLogin();
        data.transactions = user.getWallet().getTransactions();
        data.budgets = getCurrentBudgets(user);

        try {
            mapper.writeValue(new File(filename), data);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка экспорта", e);
        }
    }

    public void importStatsFromFile(User user, String filename) throws IOException {
        ObjectMapper mapper = baseMapper();
        mapper.registerSubtypes(Income.class, Expense.class); // критично для десериализации

        @SuppressWarnings("unchecked")
        Map<String, Object> report = mapper.readValue(new File(filename), Map.class);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> transList =
                (List<Map<String, Object>>) report.get("transactions");
        if (transList == null) {
            throw new IllegalArgumentException("Файл не содержит транзакций");
        }

        Map<String, Transaction> existingById = new HashMap<>();
        for (Transaction t : user.getWallet().getTransactions()) {
            existingById.put(t.getId(), t);
        }

        for (Map<String, Object> transMap : transList) {
            String id = (String) transMap.get("id");
            String category = (String) transMap.get("category");
            double amount = ((Number) transMap.get("amount")).doubleValue();
            String type = (String) transMap.get("type");
            String counterparty = (String) transMap.get("counterparty");

            Transaction imported;
            if ("INCOME".equals(type)) {
                imported = new Income(id, category, amount, counterparty);
            } else if ("EXPENSE".equals(type)) {
                imported = new Expense(id, category, amount, counterparty);
            } else {
                continue;
            }

            if (existingById.containsKey(id)) {
                Transaction existing = existingById.get(id);
                existing.setCategory(category);
                existing.setAmount(amount);
                existing.setCounterparty(counterparty);
            } else {
                user.getWallet().getTransactions().add(imported);
            }
        }

        @SuppressWarnings("unchecked")
        Map<String, Map<String, Object>> budgetData =
                (Map<String, Map<String, Object>>) report.get("budgets");
        if (budgetData != null) {
            Map<String, Budget> restoredBudgets = new HashMap<>();
            for (Map.Entry<String, Map<String, Object>> entry : budgetData.entrySet()) {
                String category = entry.getKey();
                Map<String, Object> attrs = entry.getValue();
                double limit = (Double) attrs.get("limit");
                Budget budget = new Budget(limit);
                restoredBudgets.put(category, budget);
            }
            user.getWallet().getBudgets().putAll(restoredBudgets);
        }

        recalculateBudgets(user);
        userService.saveAll();
    }

    private void recalculateBudgets(User user) {
        user.getWallet().getBudgets().values().forEach(b -> b.setSpent(0.0));

        for (Transaction t : user.getWallet().getTransactions()) {
            if (t instanceof Expense) {
                user.getWallet()
                        .getBudgets()
                        .computeIfAbsent(t.getCategory(), k -> new Budget(Budget.INFINITE))
                        .addExpense(t.getAmount());
            }
        }
    }

    private void applyExpenseToBudget(User user, String category, double amount) {
        user.getWallet()
                .getBudgets()
                .computeIfAbsent(category, k -> new Budget(Budget.INFINITE))
                .addExpense(amount);
    }

    private Transaction findTransaction(User user, String id) {
        return user.getWallet().getTransactions().stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Операция не найдена"));
    }

    private static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private static ObjectMapper baseMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }

    private static void validateUser(User user) {
        if (user == null) throw new IllegalArgumentException("Пользователь не задан");
    }

    private static void validateCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }
    }

    private static void validateAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
    }

    public static class ExportData {
        public String user;
        public List<Transaction> transactions;
        public Map<String, Budget> budgets;
    }
}
