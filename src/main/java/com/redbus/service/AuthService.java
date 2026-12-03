package com.redbus.service;

import com.redbus.exception.ValidationException;
import com.redbus.model.User;
import com.redbus.repository.UserRepository;
import com.redbus.service.validation.EmailCheck;
import com.redbus.service.validation.NotEmptyCheck;
import com.redbus.service.validation.PhoneCheck;
import com.redbus.service.validation.RegistrationCheck;
import com.redbus.service.validation.RegistrationForm;
import java.util.Optional;

public class AuthService {

    private final UserRepository users;
    private final RegistrationCheck registrationChecks;
    private User currentUser;

    public AuthService(UserRepository users) {
        this.users = users;
        // same order as the old if statements
        registrationChecks = new NotEmptyCheck("UserName", RegistrationForm::getUserName);
        registrationChecks
                .then(new NotEmptyCheck("Password", RegistrationForm::getPassword))
                .then(new NotEmptyCheck("UserId", RegistrationForm::getUserId))
                .then(new EmailCheck())
                .then(new PhoneCheck());
    }

    public boolean canRegister() {
        return !users.isFull();
    }

    public int maxUsers() {
        return users.capacity();
    }

    public User register(String userName, String password, String userId, String email, String phone)
            throws ValidationException {
        registrationChecks.check(new RegistrationForm(userName, password, userId, email, phone));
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
