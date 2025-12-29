package org.example.cli;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Scanner;
import org.example.model.Budget;
import org.example.model.Transaction;
import org.example.model.User;
import org.example.service.FinanceService;
import org.example.service.UserService;

public class FinanceCLI {
    private final Scanner scanner;
    private final UserService userService;
    private final FinanceService financeService;
    private boolean running;

    // Конструктор
    public FinanceCLI() {
        this.scanner = new Scanner(System.in);
        this.userService = new UserService();
        this.financeService = new FinanceService(userService);
        this.running = true;
    }

    // Запуск CLI
    public void start() {
        System.out.println("Добро пожаловать в Finance Manager!");
        System.out.println("Введите команду 'help', чтобы увидеть список доступных команд\n");

        while (running) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            try {
                processCommand(input);
                if (input.equalsIgnoreCase("exit")) {
                    break;
                }
            } catch (RuntimeException e) {
                if (!e.getMessage().equals("AUTH")) {
                    System.err.println("Ошибка: " + e.getMessage());
                }
            }
        }

        // Сохранение всех данных пользователей при выходе
        userService.saveAll();
        System.out.println("Завершение работы ...");
    }

    // Все команды
    private void processCommand(String input) {
        String[] parts = input.split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1].trim() : "";

        switch (command) {
            case "help" -> showHelp();
            case "register" -> handleRegister(args);
            case "login" -> handleLogin(args);
            case "logout" -> handleLogout();
            case "add-income" -> handleAddIncome(args);
            case "add-expense" -> handleAddExpense(args);
            case "set-budget" -> handleSetBudget(args);
            case "edit-budget" -> handleEditBudget(args);
            case "delete-budget" -> handleDeleteBudget(args);
            case "list-users" -> listUsers();
            case "transfer" -> handleTransfer(args);
            case "delete-category" -> handleDeleteCategory(args);
            case "list-transactions" -> listTransactions();
            case "delete-transaction" -> handleDeleteTransaction(args);
            case "update-transaction" -> handleUpdateTransaction(args);
            case "stats" -> showStats();
            case "export-stats" -> handleExportStats(args);
            case "import-stats" -> handleImportStats(args);
            case "clear" -> clearConsole();
            case "exit" -> handleExit();
            default ->
                    System.out.println(
                            "Неизвестная команда. Введите: 'help', для просмотра списка доступных команд");
        }
    }

    private void showHelp() {
        System.out.println(
                """
                          ---------------------------------------------------------------------------------
                          register <логин> <пароль>    -    зарегистрировать пользователя
                          ---------------------------------------------------------------------------------
                          login <логин> <пароль>    -    войти
                          ---------------------------------------------------------------------------------
                          logout    -    выйти из аккаунта
                          ---------------------------------------------------------------------------------
                          add-income <категория> <сумма>    -    добавить доход
                          ---------------------------------------------------------------------------------
                          add-expense <категория> <сумма>    -    добавить расход
                          ---------------------------------------------------------------------------------
                          set-budget <категория> <лимит>    -    установить бюджет
                          ---------------------------------------------------------------------------------
                          edit-budget <категория> <лимит>    -    изменить существующий бюджет
                          ---------------------------------------------------------------------------------
                          delete-budget <категория>    -    снять лимит бюджета
                          ---------------------------------------------------------------------------------
                          list-users    -    показать список пользователей
                          ---------------------------------------------------------------------------------
                          transfer <получатель> <сумма>    -    перевести деньги другому пользователю
                          ---------------------------------------------------------------------------------
                          delete-category <название>    -    удалить категорию и все операции
                          ---------------------------------------------------------------------------------
                          list-transactions    -    показать все операции с ID
                          ---------------------------------------------------------------------------------
                          delete-transaction <ID>    -    удалить операцию по ID
                          ---------------------------------------------------------------------------------
                          update-transaction <ID> <категория> [сумма]    -    изменить операцию
                          ---------------------------------------------------------------------------------
                          stats    -    показать статистику
                          ---------------------------------------------------------------------------------
                          export-stats <название файла>    -    сохранить статистику в JSON-файл
                          ---------------------------------------------------------------------------------
                          import-stats <название файла>    -    загрузить данные из JSON-файла
                          ---------------------------------------------------------------------------------
                          clear    -    очистить терминал
                          ---------------------------------------------------------------------------------
                          exit    -    выйти
                          ---------------------------------------------------------------------------------
                        """);
    }

    // Команда register
    private void handleRegister(String args) {
        String[] parts = args.split("\\s+", 2);
        if (parts.length != 2) {
            System.out.println("Использование: register <логин> <пароль>");
            return;
        }
        if (userService.register(parts[0], parts[1])) {
            System.out.println("Пользователь зарегистрирован: " + parts[0]);
        } else {
            System.out.println("Не удалось зарегистрировать (логин занят или пустой)");
        }
    }

    // Команда login
    private void handleLogin(String args) {
        String[] parts = args.split("\\s+", 2);
        if (parts.length != 2) {
            System.out.println("Использование: login <логин> <пароль>");
            return;
        }
        if (userService.login(parts[0], parts[1])) {
            System.out.println("Вход выполнен: " + parts[0]);
        } else {
            System.out.println("Неверный логин или пароль");
        }
    }

    // Команда logout
    private void handleLogout() {
        if (userService.getCurrentUser() == null) {
            System.out.println("Вы не авторизованы");
            return;
        }
        userService.logout();
        System.out.println("Вы вышли из аккаунта");
    }

    // Команда add-income
    private void handleAddIncome(String args) {
        ensureAuthenticated();
        String[] parts = args.split("\\s+", 2);
        if (parts.length != 2) {
            System.out.println("Использование: add-income <категория> <сумма>");
            return;
        }
        try {
            double amount = Double.parseDouble(parts[1]);
            financeService.addIncome(userService.getCurrentUser(), parts[0], amount);
            System.out.println("Доход добавлен: " + parts[0] + " - " + amount);
        } catch (NumberFormatException e) {
            System.out.println("Сумма должна быть числом");
        }
    }

    // Команда add-expense
    private void handleAddExpense(String args) {
        ensureAuthenticated();
        String[] parts = args.split("\\s+", 2);
        if (parts.length != 2) {
            System.out.println("Использование: add-expense <категория> <сумма>");
            return;
        }
        try {
            double amount = Double.parseDouble(parts[1]);
            financeService.addExpense(userService.getCurrentUser(), parts[0], amount);
            System.out.println("Расход добавлен: " + parts[0] + " - " + amount);

            if (financeService.isOverBudget(userService.getCurrentUser(), parts[0])) {
                System.out.println("Внимание! Превышен бюджет в категории '" + parts[0] + "'");
            }
            if (financeService.hasNegativeBalance(userService.getCurrentUser())) {
                System.err.println("Внимание! Расходы превысили доходы!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Сумма должна быть числом");
        }
    }

    // Команда set-budget
    private void handleSetBudget(String args) {
        ensureAuthenticated();
        String[] parts = args.split("\\s+", 2);
        if (parts.length != 2) {
            System.out.println("Использование: set-budget <категория> <лимит>");
            return;
        }
        try {
            double limit = Double.parseDouble(parts[1]);
            financeService.setBudget(userService.getCurrentUser(), parts[0], limit);
            System.out.println("Бюджет установлен: " + parts[0] + " - " + limit);
        } catch (NumberFormatException e) {
            System.out.println("Лимит должен быть числом");
        }
    }

    // Команда edit-budget
    private void handleEditBudget(String args) {
        ensureAuthenticated();
        String[] parts = args.split("\\s+", 2);
        if (parts.length != 2) {
            System.out.println("Использование: edit-budget <категория> <новый_лимит>");
            return;
        }
        try {
            double newLimit = Double.parseDouble(parts[1]);
            financeService.setBudget(userService.getCurrentUser(), parts[0], newLimit);
            System.out.println("Бюджет обновлён: " + parts[0] + " - " + newLimit);
        } catch (NumberFormatException e) {
            System.out.println("Лимит должен быть числом");
        }
    }

    // Команда delete-budget
    private void handleDeleteBudget(String args) {
        ensureAuthenticated();
        if (args.isEmpty()) {
            System.out.println("Укажите категорию: delete-budget <название>");
            return;
        }
        financeService.deleteBudget(userService.getCurrentUser(), args);
        System.out.println("Бюджет удалён (лимит теперь не ограничен)");
    }

    // Команда list-users
    private void listUsers() {
        ensureAuthenticated();
        var logins = userService.getUsers().keySet();
        if (logins.isEmpty()) {
            System.out.println("Нет пользователей");
            return;
        }
        System.out.println("\nПользователи:");
        String currentLogin = userService.getCurrentUser().getLogin();
        for (String login : logins) {
            if (login.equals(currentLogin)) {
                System.out.println("- " + login + " (вы)");
            } else {
                System.out.println("- " + login);
            }
        }
    }

    // Команда transfer
    private void handleTransfer(String args) {
        ensureAuthenticated();
        String[] parts = args.split("\\s+", 2);
        if (parts.length != 2) {
            System.out.println("Использование: transfer <получатель> <сумма>");
            return;
        }
        String recipient = parts[0];
        try {
            double amount = Double.parseDouble(parts[1]);
            financeService.transfer(userService.getCurrentUser(), recipient, amount);
            System.out.println("Перевод выполнен: " + amount + " -> " + recipient);
        } catch (NumberFormatException e) {
            System.out.println("Сумма должна быть числом");
        }
    }

    // Команда delete-category
    private void handleDeleteCategory(String args) {
        ensureAuthenticated();
        if (args.isEmpty()) {
            System.out.println("Укажите категорию: delete-category <название>");
            return;
        }
        if (financeService.deleteCategory(userService.getCurrentUser(), args)) {
            System.out.println("Категория и все операции удалены");
        } else {
            System.out.println("Категория '" + args + "' не найдена");
        }
    }

    // Команда list-transactions
    private void listTransactions() {
        ensureAuthenticated();
        User user = userService.getCurrentUser();
        var transactions = user.getWallet().getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("Нет операций");
            return;
        }
        System.out.println("\nВаши операции:");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM HH:mm");
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            String typeLabel = "INCOME".equals(t.getType()) ? "Доход" : "Расход";
            String id = t.getId();
            String dateTime = t.getTimestamp().format(formatter);
            String extraInfo = "";

            if ("Перевод".equals(t.getCategory()) && t.getCounterparty() != null) {
                String arrow = (t instanceof org.example.model.Expense) ? " -> " : " <- ";
                extraInfo = arrow + t.getCounterparty();
            }

            System.out.printf(
                    "[%d] ID: %s | %s | %s | %s | %.2f%s\n",
                    i + 1, id, dateTime, typeLabel, t.getCategory(), t.getAmount(), extraInfo);
        }
    }

    // Команда delete-transaction
    private void handleDeleteTransaction(String args) {
        ensureAuthenticated();
        if (args.isEmpty()) {
            System.out.println("Укажите ID операции: delete-transaction <ID>");
            return;
        }
        financeService.deleteTransaction(userService.getCurrentUser(), args);
        System.out.println("Операция удалена");
    }

    // Команда update-transaction
    private void handleUpdateTransaction(String args) {
        ensureAuthenticated();
        String[] parts = args.split("\\s+", 3);
        if (parts.length < 2) {
            System.out.println(
                    "Использование: update-transaction <ID> <новая_категория> [новая_сумма]");
            return;
        }
        String id = parts[0];
        String newCategory = parts[1];
        Double newAmount = null;
        if (parts.length == 3) {
            try {
                newAmount = Double.parseDouble(parts[2]);
            } catch (NumberFormatException e) {
                System.out.println("Неверный формат суммы");
                return;
            }
        }
        financeService.updateTransaction(userService.getCurrentUser(), id, newCategory, newAmount);
        System.out.println("Операция обновлена");
    }

    // Команда stats
    private void showStats() {
        ensureAuthenticated();
        User user = userService.getCurrentUser();

        double totalIncome = financeService.getTotalIncome(user);
        double totalExpense = financeService.getTotalExpense(user);

        System.out.println("\nСтатистика по финансам:");
        System.out.printf("Доходы: %.2f\n", totalIncome);
        System.out.printf("Расходы: %.2f\n", totalExpense);
        System.out.printf("Баланс: %.2f\n", totalIncome - totalExpense);

        var incomeByCat = financeService.getIncomeByCategory(user);
        var expenseByCat = financeService.getExpenseByCategory(user);
        var budgets = financeService.getCurrentBudgets(user);

        // Доходы по категориям
        if (!incomeByCat.isEmpty()) {
            System.out.println("\nДоходы по категориям:");
            incomeByCat.forEach((cat, sum) -> System.out.printf("  %s: %.2f\n", cat, sum));
        }

        // Расходы по категориям
        if (!expenseByCat.isEmpty()) {
            System.out.println("\nРасходы по категориям:");
            expenseByCat.forEach(
                    (cat, sum) -> {
                        String budgetInfo = "";
                        if (budgets.containsKey(cat)) {
                            Budget budget = budgets.get(cat);
                            if (budget.getLimit() != Budget.INFINITE) {
                                double remaining = budget.getRemaining();
                                budgetInfo =
                                        String.format(
                                                " | Бюджет: %.2f, Осталось: %.2f",
                                                budget.getLimit(), remaining);
                                if (remaining < 0) {
                                    budgetInfo += " (превышен)";
                                }
                            }
                        }
                        System.out.printf("  %s: %.2f%s\n", cat, sum, budgetInfo);
                    });
        }
        boolean hasVisibleBudgets =
                budgets.values().stream().anyMatch(b -> b.getLimit() != Budget.INFINITE);

        if (hasVisibleBudgets) {
            System.out.println("\nБюджеты:");
            budgets.entrySet().stream()
                    .filter(entry -> entry.getValue().getLimit() != Budget.INFINITE)
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(
                            entry -> {
                                String category = entry.getKey();
                                Budget budget = entry.getValue();
                                double remaining = budget.getRemaining();
                                System.out.printf(
                                        "  %s: %.2f, Осталось: %.2f",
                                        category, budget.getLimit(), remaining);
                                if (remaining < 0) {
                                    System.out.print(" (превышен)");
                                }
                                System.out.println();
                            });
        }
    }

    // Команда export-stats
    private void handleExportStats(String args) {
        ensureAuthenticated();
        if (args.isEmpty()) {
            System.out.println("Укажите имя файла: export-stats <файл>");
            return;
        }
        String filename = args;
        if (!filename.endsWith(".json")) {
            filename += ".json";
        }
        financeService.exportStatsToFile(userService.getCurrentUser(), filename);
        System.out.println("Отчёт сохранён в файл: " + filename);
    }

    // Команда import-stats
    private void handleImportStats(String args) {
        ensureAuthenticated();
        if (args.isEmpty()) {
            System.out.println("Укажите файл: import-stats <файл.json>");
            return;
        }
        String filename = args.endsWith(".json") ? args : args + ".json";

        try {
            financeService.importStatsFromFile(userService.getCurrentUser(), filename);
            System.out.println("Данные успешно импортированы из: " + filename);
        } catch (java.io.FileNotFoundException e) {
            System.out.println("Ошибка импорта: файл не найден — " + filename);
        } catch (Exception e) {
            System.err.println("Ошибка импорта: " + e.getMessage());
        }
    }

    // Команда clear
    private static void clearConsole() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("Не удалось очистить терминал");
        }
    }

    // Команда exit
    private void handleExit() {
        running = false;
    }

    // Проверка авторизации
    private void ensureAuthenticated() {
        if (userService.getCurrentUser() == null) {
            System.out.println("Сначала войдите в систему (команда 'login')");
            throw new RuntimeException("AUTH");
        }
    }
}
