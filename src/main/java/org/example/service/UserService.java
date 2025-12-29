package org.example.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.example.model.User;
import org.example.storage.FileStorage;

public class UserService {
    private final Map<String, User> users;
    private final FileStorage storage;
    private User currentUser;

    public UserService() {
        this.storage = new FileStorage();
        this.users = new ConcurrentHashMap<>(storage.loadUsers());
    }

    // Регистрация
    public boolean register(String login, String password) {
        if (login == null || login.isBlank()) return false;
        if (password == null || password.isBlank()) return false;

        if (users.containsKey(login)) {
            return false;
        }
        users.put(login, new User(login, password));
        storage.saveUsers(users);
        return true;
    }

    // Аутентификация
    public boolean login(String login, String password) {
        User user = users.get(login);
        if (user != null && user.getPassword().equals(password)) {
            this.currentUser = user;
            return true;
        }
        return false;
    }

    public void logout() {
        this.currentUser = null;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public User findUserByLogin(String login) {
        return users.get(login);
    }

    public void saveAll() {
        storage.saveUsers(users);
    }
}
