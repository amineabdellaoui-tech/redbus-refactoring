package com.redbus.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.exception.ValidationException;
import com.redbus.repository.InMemoryUserRepository;
import com.redbus.service.AuthService;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserAuthConsoleTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        System.setOut(new PrintStream(out, true));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    // bug from the original code: the first line typed as username was lost
    @Test
    void registrationKeepsTheFirstUsernameTyped() throws ValidationException {
        AuthService auth = new AuthService(new InMemoryUserRepository(2));
        Scanner in = new Scanner("2\nbob\npass123\nU1\nbob@mail.com\n0612345678\n3\n3\n");

        new UserAuthConsole(in, auth, user -> { }).run();

        assertTrue(auth.login("bob", "pass123").isPresent());
    }
}
