package com.redbus.ui;

import com.redbus.model.Bus;

// same text as Bus.show()
public class ShortBusPrinter extends BusPrinter {

    @Override
    protected String header(Bus bus) {
        return "Bus No: " + bus.getBusNo();
    }

    @Override
    protected String seats(Bus bus) {
        return "\tAvailable Seats: " + bus.getAvailableSeats() + "\tTotal Seats: " + bus.getTotalSeats();
    }

    @Override
    protected String footer(Bus bus) {
        return "\n ";
    }
}
