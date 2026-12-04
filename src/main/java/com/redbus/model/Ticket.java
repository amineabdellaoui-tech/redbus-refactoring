package com.redbus.model;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Ticket {
    private static final String EXPORT_FILE_NAME = "Ticket_RedBus.txt";

    private final double ticketId;
    private final String userId;
    private final String busNo;
    private final Seat[] seats;
    private final Passenger[] passengers;
    private final double totalFare;
    private final Date bookingDate;
    private final Bus bus;
    private TicketState state;


    private final Date travelDate;

    public Ticket(double ticketId, String userId, String busNo, Seat[] seats, Passenger[] passengers,
                  double totalFare, Date bookingDate, Bus bus, BookingStatus status, Date travelDate) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.busNo = busNo;
        this.seats = seats == null ? null : seats.clone();
        this.passengers = passengers.clone();
        this.totalFare = totalFare;
        this.bookingDate = bookingDate;
        this.bus = bus;
        this.state = TicketState.of(status);
        this.travelDate = travelDate == null
                ? null
                : new Date(travelDate.getTime());
    }


    public void confirm() { state = state.confirm(); }

    public void cancel() { state = state.cancel(); }

    public BookingStatus getStatus() { return state.status(); }


    public double getTicketId() { return ticketId; }
    public String getUserId() { return userId; }
    public String getBusNo() { return busNo; }
    public Bus getBus() { return bus; }
    public Seat[] getSeats() { return seats == null ? null : seats.clone(); }
    public Passenger[] getPassengers() { return passengers.clone(); }
    public double getTotalFare() { return totalFare; }
    public Date getBookingDate() { return bookingDate; }
    public Date getTravelDate() {
        return travelDate == null
                ? null
                : new Date(travelDate.getTime());
    }


    public void getSummary() {
        new TicketPrinter().printSummary(this);
    }

    public void showTicket() {
        BookingStatus before = getStatus();
        confirm();
        new TicketPrinter().print(this, before);
    }

    public void downloadTicket() {
        try {
            confirm();
            new TicketExporter().export(this, EXPORT_FILE_NAME);
            System.out.println("\n\nTicket successfully saved to: " + EXPORT_FILE_NAME);
            System.out.println("You can find the file in the current application directory.");
        } catch (IOException e) {
            System.err.println("\nERROR: Could not write ticket to file " + EXPORT_FILE_NAME + ".");
            System.err.println("Reason: " + e.getMessage());
        }
    }

}