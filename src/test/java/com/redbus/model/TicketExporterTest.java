
package com.redbus.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TicketExporterTest {

    @TempDir
    Path tempDir;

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
    void shouldExportTicketDetailsToFile() throws IOException {
        Seat[] seats = {
                new Seat(1, "Normal"),
                new Seat(2, "Normal")
        };

        Ticket ticket = createTicket(seats);
        Path file = tempDir.resolve("ticket.txt");

        TicketExporter exporter = new TicketExporter();
        exporter.export(ticket, file.toString());

        assertTrue(Files.exists(file));

        String content = Files.readString(file);

        assertTrue(content.contains("Ticket ID: 12345"));
        assertTrue(content.contains("Bus: TEST-1"));
        assertTrue(content.contains("Route: Marrakech -> Casablanca"));
        assertTrue(content.contains("Ahmed"));
        assertTrue(content.contains("Sara"));
        assertTrue(content.contains("Seat No: 1"));
        assertTrue(content.contains("Seat No: 2"));
        assertTrue(content.contains("Passengers: 2"));
        assertTrue(content.contains("Total Fare: Rs. 500.00"));
        assertTrue(content.contains("Booking Status: Confirmed"));
        assertTrue(content.contains("HAPPY JOURNEY!"));
    }

    @Test
    void shouldExportMessageWhenNoSeatsAreSelected() throws IOException {
        Ticket ticket = createTicket(null);
        Path file = tempDir.resolve("ticket-no-seats.txt");

        TicketExporter exporter = new TicketExporter();
        exporter.export(ticket, file.toString());

        String content = Files.readString(file);

        assertTrue(content.contains("No seats selected"));
    }

    @Test
    void shouldThrowIOExceptionWhenFilePathIsInvalid() {
        Ticket ticket = createTicket(new Seat[]{
                new Seat(1, "Normal")
        });

        Path invalidFile = tempDir
                .resolve("missing-directory")
                .resolve("ticket.txt");

        TicketExporter exporter = new TicketExporter();

        assertThrows(
                IOException.class,
                () -> exporter.export(ticket, invalidFile.toString())
        );
    }
}
