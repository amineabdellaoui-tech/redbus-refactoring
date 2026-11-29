package com.redbus.ui;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

// was duplicated in add and update
public class DateInput {

    private final Scanner in;

    public DateInput(Scanner in) {
        this.in = in;
    }

    public Date read() {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        formatter.setLenient(false);
        while (true) {
            System.out.println("\nEnter a date in the format DD/MM/YYYY (e.g., 31/12/2025):");
            String text = in.nextLine();
            try {
                Date date = formatter.parse(text);
                System.out.println("\nValid date entered!");
                return date;
            } catch (ParseException e) {
                System.err.println("Error: '" + text + "' is in a WRONG FORMAT or is an invalid date. Please use DD/MM/YYYY.");
            }
        }
    }
}
