package com.redbus.ui;

import com.redbus.model.Bus;

// the admin list also shows the driver, booked seats and money
public class AdminBusPrinter extends BusPrinter {

    @Override
    protected String header(Bus bus) {
        return "Bus No: " + bus.getBusNo() + " Driver : " + bus.getDriverName();
    }

    @Override
    protected String seats(Bus bus) {
        return "\tBooked Seats: " + bus.getBookedSeats()
                + "\tAvailable Seats: " + bus.getAvailableSeats()
                + "\tTotal Seats: " + bus.getTotalSeats();
    }

    @Override
    protected String footer(Bus bus) {
        return "\nPer Seat Ticket Price: " + bus.calculateFare(1)
                + "\tTotal Amount Recieved for today's collection: " + bus.calculateFare(bus.getBookedSeats());
    }
}
