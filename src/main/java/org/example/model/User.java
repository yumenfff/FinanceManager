package org.example.model;

public class User {
    private String login;
    private String password;
    private Wallet wallet;

    // Конструктор для Jackson
    public User() {}

    // Основной конструктор
    public User(String login, String password) {
        this.login = login;
        this.password = password;
        this.wallet = new Wallet(login, new java.util.ArrayList<>(), new java.util.HashMap<>());
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
    }
}
