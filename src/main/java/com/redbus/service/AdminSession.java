package com.redbus.service;

public class AdminSession {

    private final String adminUserName;
    private final String adminPassword;
    private boolean loggedIn;

    public AdminSession(String adminUserName, String adminPassword) {
        this.adminUserName = adminUserName;
        this.adminPassword = adminPassword;
    }

    public boolean login(String userName, String password) {
        loggedIn = adminUserName.equals(userName) && adminPassword.equals(password);
        return loggedIn;
    }

    public void logout() {
        loggedIn = false;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }
}
