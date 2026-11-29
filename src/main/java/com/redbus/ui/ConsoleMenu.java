package com.redbus.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

// menu loop, each option is a MenuCommand
public class ConsoleMenu {

    private final Scanner in;
    private final MenuCommand header;
    private final String invalidChoiceMessage;
    private final Map<Integer, Option> options = new LinkedHashMap<>();

    public ConsoleMenu(Scanner in, MenuCommand header, String invalidChoiceMessage) {
        this.in = in;
        this.header = header;
        this.invalidChoiceMessage = invalidChoiceMessage;
    }

    public ConsoleMenu option(int key, String label, MenuCommand command) {
        options.put(key, new Option(label, command, false));
        return this;
    }

    // runs the command then leaves the menu
    public ConsoleMenu exitOption(int key, String label, MenuCommand command) {
        options.put(key, new Option(label, command, true));
        return this;
    }

    public void run() {
        while (true) {
            header.execute();
            for (Map.Entry<Integer, Option> entry : options.entrySet()) {
                System.out.println(entry.getKey() + ". " + entry.getValue().label);
            }
            System.out.print("Enter your choice: ");

            if (!in.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                in.next();
                continue;
            }
            int choice = in.nextInt();
            in.nextLine();

            Option option = options.get(choice);
            if (option == null) {
                System.out.println(invalidChoiceMessage);
                continue;
            }
            option.command.execute();
            if (option.exit) {
                return;
            }
        }
    }

    private static class Option {
        private final String label;
        private final MenuCommand command;
        private final boolean exit;

        Option(String label, MenuCommand command, boolean exit) {
            this.label = label;
            this.command = command;
            this.exit = exit;
        }
    }
}
