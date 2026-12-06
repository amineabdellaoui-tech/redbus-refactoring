
package com.redbus.model;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TicketPrinterTest {

    private Ticket createTicket(Seat[] seats) {
        Passenger[] passengers = {
                new Passenger(21, "Ahmed", Gender.M),
                new Passenger(23, "Sara", Gender.F)
        };

        Bus bus = new BusBuilder()
                .number("TEST-1")
                .type(BusType.NORMAL)
                .route("Marrakech", "Casablanca")
                .departure(new Date(), 10, 30)
                .seats(2, "Normal")
                .distanceKm(200)
                .build();

        return new Ticket(
                12345,
                "USER-1",
                bus.getBusNo(),
                seats,
                passengers,
                500.0,
                new Date(),
                bus,
                BookingStatus.Confirmed,
                new Date()
        );
    }

    @Test
    void shouldPrintTicketDetails() {
        Seat[] seats = {
                new Seat(1, "Normal"),
                new Seat(2, "Normal")
        };

        Ticket ticket = createTicket(seats);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TicketPrinter printer = new TicketPrinter(new PrintStream(output));

        printer.print(ticket, BookingStatus.Pending);

        String result = output.toString();

        assertTrue(result.contains("Ticket ID:12345.0"));
        assertTrue(result.contains("Bus: TEST-1"));
        assertTrue(result.contains("Route: Marrakech -> Casablanca"));
        assertTrue(result.contains("Passengers: 2"));
        assertTrue(result.contains("Total Fare: 500.00"));
        assertTrue(result.contains("Booking Status: Pending"));
        assertTrue(result.contains("Ahmed"));
        assertTrue(result.contains("Sara"));
        assertTrue(result.contains("Seat No: 1"));
        assertTrue(result.contains("Seat No: 2"));
        assertTrue(result.contains("THANK YOU FOR BOOKING!"));
    }

    @Test
    void shouldPrintNoSeatsSelectedWhenSeatsAreNull() {
        Ticket ticket = createTicket(null);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TicketPrinter printer = new TicketPrinter(new PrintStream(output));

        printer.print(ticket, BookingStatus.Pending);

        assertTrue(output.toString().contains("No seats selected"));
    }

    @Test
    void shouldPrintTicketSummary() {
        Ticket ticket = createTicket(new Seat[]{
                new Seat(1, "Normal")
        });

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TicketPrinter printer = new TicketPrinter(new PrintStream(output));

        printer.printSummary(ticket);

        String result = output.toString();

        assertTrue(result.contains("USER-1"));
        assertTrue(result.contains("Marrakech"));
        assertTrue(result.contains("Casablanca"));
        assertTrue(result.contains("500.0"));
        assertTrue(result.contains("Confirmed"));
    }
}
