package com.redbus.model;

import java.io.PrintStream;

public class TicketPrinter {
    private final PrintStream out;

    public TicketPrinter() {
        this(System.out);
    }

    public TicketPrinter(PrintStream out) {
        this.out = out;
    }


}