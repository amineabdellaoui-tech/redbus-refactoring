package com.redbus.service;

import com.redbus.exception.ValidationException;
import com.redbus.model.User;
import com.redbus.repository.UserRepository;
import java.util.Optional;

public class AuthService {

    private static final String EMAIL_PATTERN = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
    private static final String PHONE_PATTERN = "\\d{10}";

    private final UserRepository users;
    private User currentUser;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public boolean canRegister() {
        return !users.isFull();
    }

    public int maxUsers() {
        return users.capacity();
    }

    public User register(String userName, String password, String userId, String email, String phone)
            throws ValidationException {
        requireNotEmpty(userName, "UserName");
        requireNotEmpty(password, "Password");
        requireNotEmpty(userId, "UserId");
        if (email == null || !email.matches(EMAIL_PATTERN)) {
            throw new ValidationException(" ERROR: Invalid Email format.");
        }
        if (phone == null || !phone.matches(PHONE_PATTERN)) {
            throw new ValidationException(" ERROR: Phone number must be exactly 10 digits.");
        }
        User user = new User(userName, password, userId, email, Long.parseLong(phone));
        users.add(user);
        return user;
    }

    public Optional<User> login(String userName, String password) throws ValidationException {
        requireNotEmpty(userName, "UserName");
        requireNotEmpty(password, "Password");
        currentUser = users.findByCredentials(userName, password).orElse(null);
        return Optional.ofNullable(currentUser);
    }

    public void logout() {
        currentUser = null;
    }

    public Optional<User> currentUser() {
        return Optional.ofNullable(currentUser);
    }

    private void requireNotEmpty(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("ERROR: " + fieldName + " cannot be empty.");
        }
    }
}
