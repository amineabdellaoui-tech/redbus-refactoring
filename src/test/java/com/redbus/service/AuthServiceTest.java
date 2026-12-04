package com.redbus.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.exception.ValidationException;
import com.redbus.model.User;
import com.redbus.repository.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class AuthServiceTest {

    private InMemoryUserRepository users;
    private AuthService auth;

    @BeforeEach
    void setUp() {
        users = new InMemoryUserRepository(2);
        auth = new AuthService(users);
    }

    @Test
    void registerThenLogin() throws ValidationException {
        auth.register("amine", "pass123", "U100", "amine@mail.com", "0612345678");

        User user = auth.login("amine", "pass123").get();
        assertEquals("U100", user.getUserId());
        assertEquals(612345678L, user.getPhoneNum());
        assertEquals(user, auth.currentUser().get());
    }

    @Test
    void wrongPasswordGivesNoUser() throws ValidationException {
        auth.register("amine", "pass123", "U100", "amine@mail.com", "0612345678");

        assertFalse(auth.login("amine", "nope").isPresent());
        assertFalse(auth.currentUser().isPresent());
    }

    @Test
    void logoutForgetsTheUser() throws ValidationException {
        auth.register("amine", "pass123", "U100", "amine@mail.com", "0612345678");
        auth.login("amine", "pass123");

        auth.logout();
        assertFalse(auth.currentUser().isPresent());
    }

    @ParameterizedTest
    @CsvSource({"' ', p, id, UserName", "u, ' ', id, Password", "u, p, ' ', UserId"})
    void emptyFieldsAreRefused(String name, String pass, String id, String field) {
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register(name, pass, id, "a@b.com", "0612345678"));
        assertEquals("ERROR: " + field + " cannot be empty.", e.getMessage());
    }

    @Test
    void badEmailIsRefused() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register("u", "p", "id", "not-an-email", "0612345678"));
        assertEquals(" ERROR: Invalid Email format.", e.getMessage());
    }

    // boundary values around 10 digits, and a phone with letters
    @ParameterizedTest
    @ValueSource(strings = {"061234567", "06123456789", "06123abc78"})
    void phoneMustHaveExactly10Digits(String phone) {
        ValidationException e = assertThrows(ValidationException.class,
                () -> auth.register("u", "p", "id", "a@b.com", phone));
        assertEquals(" ERROR: Phone number must be exactly 10 digits.", e.getMessage());
        assertEquals(0, users.count());
    }

    @Test
    void loginWithEmptyNameIsRefused() {
        assertThrows(ValidationException.class, () -> auth.login("", "x"));
    }

    @Test
    void registrationStopsWhenRepositoryIsFull() throws ValidationException {
        assertTrue(auth.canRegister());
        auth.register("u1", "p", "1", "u1@mail.com", "0611111111");
        auth.register("u2", "p", "2", "u2@mail.com", "0622222222");

        assertFalse(auth.canRegister());
        assertEquals(2, auth.maxUsers());
    }
}
