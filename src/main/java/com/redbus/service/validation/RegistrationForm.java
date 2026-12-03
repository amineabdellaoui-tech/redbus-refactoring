package com.redbus.service.validation;

// what the user typed in the registration screen
public class RegistrationForm {
    private final String userName;
    private final String password;
    private final String userId;
    private final String email;
    private final String phone;

    public RegistrationForm(String userName, String password, String userId, String email, String phone) {
        this.userName = userName;
        this.password = password;
        this.userId = userId;
        this.email = email;
        this.phone = phone;
    }

    public String getUserName() { return userName; }
    public String getPassword() { return password; }
    public String getUserId() { return userId; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
