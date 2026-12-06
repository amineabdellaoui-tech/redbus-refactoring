package com.redbus.model;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;

public class TicketExporter {

    public void export(Ticket t, String fileName) throws IOException {
        Bus bus = t.getBus();
        Passenger[] passengers = t.getPassengers();
        Seat[] seats = t.getSeats();

        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("=========================================");
            writer.println("          BUS BOOKING E-TICKET         ");
            writer.println("=========================================");
            writer.println("--- TICKET CONFIRMATION ---");
            writer.println("Ticket ID: " + String.format("%.0f", t.getTicketId()));
            writer.println("Bus: " + t.getBusNo() + " (" + bus.getBusType() + ")");
            writer.println("Route: " + bus.getSource() + " -> " + bus.getDestination());
            writer.println("Travel Date : " + t.getTravelDate());
            writer.println("Departure Time: " + new SimpleDateFormat("HH:mm").format(t.getTravelDate()));
            writer.println("Passengers: " + passengers.length + " | Total Fare: Rs. " + String.format("%.2f", t.getTotalFare()));
            writer.println("Booking Status: " + t.getStatus());
            writer.println("--------------------------");
            writer.println("Passengers:");
            for (Passenger p : passengers) {
                writer.println(TicketFormat.passengerLine(p));
            }
            writer.println("-----------------------------------------");
            writer.println("Selected Seats:");
            if (seats != null) {
                for (Seat s : seats) {
                    if (s != null) {
                        writer.println(TicketFormat.seatLine(s));
                    }
                }
            } else {
                writer.println("No seats selected");
            }
            writer.println("-----------------------------------------");
            writer.println("Amount Paid  : Rs. " + String.format("%.2f", t.getTotalFare()));
            writer.println("Booking Date : " + t.getBookingDate());
            writer.println("Status       : " + t.getStatus());
            writer.println("=========================================");
            writer.println("               HAPPY JOURNEY!            ");
            writer.println("=========================================");
        }
    }
}
