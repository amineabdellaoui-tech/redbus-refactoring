
package com.redbus.model;

final class TicketFormat {
    private TicketFormat() { }

    static String passengerLine(Passenger p) {
        return " - " + p.getName()
                + " (Age: " + p.getAge()
                + ", Gender: " + p.getGender().name() + ")";
    }

    static String seatLine(Seat s) {
        return " - Seat No: " + s.getSeatNumber()
                + " | Type: " + s.getSeatType();
    }
}
