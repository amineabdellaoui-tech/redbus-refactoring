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


    public void print(Ticket t, BookingStatus statusBeforeDisplay) {
        Bus bus = t.getBus();
        Passenger[] passengers = t.getPassengers();
        Seat[] seats = t.getSeats();

        out.println("\n--- TICKET CONFIRMATION ---");
        out.println("Ticket ID:" + t.getTicketId());
        out.println("Bus: " + bus.getBusNo() + " (" + bus.getBusType() + ")");
        out.println("Route: " + bus.getSource() + " -> " + bus.getDestination());
        out.println("Date : " + t.getTravelDate());
        out.println("Passengers: " + passengers.length + " | Total Fare: " + String.format("%.2f", t.getTotalFare()));
        out.println("Booking Status: " + statusBeforeDisplay);
        out.println("--------------------------");
        out.println("Passengers   :");
        for (Passenger p : passengers) {
            out.println(TicketFormat.passengerLine(p));
        }
        out.println("-----------------------------------------");
        out.println("Selected Seats:");
        if (seats != null) {
            for (Seat s : seats) {
                if (s != null) {
                    out.println(TicketFormat.seatLine(s));
                }
            }
        } else {
            out.println("   No seats selected");
        }
        out.println("-----------------------------------------");
        out.println("Amount       : Rs. " + t.getTotalFare());
        out.println("Booking Date : " + t.getBookingDate());
        out.println("Status       : " + t.getStatus());
        out.println("=========================================");
        out.println("         THANK YOU FOR BOOKING!          ");
        out.println("=========================================");
    }

    public void printSummary(Ticket t) {
        Bus bus = t.getBus();
        out.println(t.getUserId() + " " + bus.getBusType() + " " + bus.getSource() + " "
                + bus.getDestination() + " " + t.getTotalFare() + " " + t.getStatus());
    }
}