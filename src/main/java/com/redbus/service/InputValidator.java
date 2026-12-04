package com.redbus.service;

public final class InputValidator {

    private InputValidator() {
        // Utility class
    }

    public static boolean validateNotEmpty(String input, String fieldName) {
        if (input == null || input.trim().isEmpty()) {
            System.out.println("ERROR: " + fieldName + " cannot be empty.");
            return false;
        }

        return true;
    }
}