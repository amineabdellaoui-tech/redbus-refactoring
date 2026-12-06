package com.redbus.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsoleMenuTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream originalOut;
    private final List<String> calls = new ArrayList<>();

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        System.setOut(new PrintStream(out, true));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    private ConsoleMenu menu(String input) {
        return new ConsoleMenu(new Scanner(input), () -> System.out.println("-- Test --"), "Bad choice")
                .option(1, "First", () -> calls.add("first"))
                .option(2, "Second", () -> calls.add("second"))
                .exitOption(3, "Quit", () -> calls.add("quit"));
    }

    @Test
    void runsTheCommandOfEachChoiceUntilExit() {
        menu("2\n1\n3\n").run();

        assertEquals(List.of("second", "first", "quit"), calls);
    }

    @Test
    void printsOptionsInOrder() {
        menu("3\n").run();

        String printed = out.toString().replace("\r\n", "\n");
        assertTrue(printed.startsWith("-- Test --\n1. First\n2. Second\n3. Quit\nEnter your choice: "));
    }

    @Test
    void unknownNumberAndTextAreHandled() {
        menu("9\nabc\n3\n").run();

        String printed = out.toString();
        assertTrue(printed.contains("Bad choice"));
        assertTrue(printed.contains("Invalid input. Please enter a number."));
        assertEquals(List.of("quit"), calls);
    }
}
