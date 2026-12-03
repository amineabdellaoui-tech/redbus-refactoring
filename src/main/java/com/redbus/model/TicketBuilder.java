package com.redbus.model;

import java.util.Date;

public class TicketBuilder {

    private double ticketId;
    private String userId;
    private String busNo;
    private Seat[] seats;
    private Passenger[] passengers;
    private double totalFare;
    private Date bookingDate;
    private Bus bus;
    private BookingStatus status;
    private Date travelDate;

    public TicketBuilder ticketId(double ticketId) {
        this.ticketId = ticketId;
        return this;
    }

    public TicketBuilder userId(String userId) {
        this.userId = userId;
        return this;
    }

    public TicketBuilder busNo(String busNo) {
        this.busNo = busNo;
        return this;
    }

    public TicketBuilder seats(Seat[] seats) {
        this.seats = seats;
        return this;
    }

    public TicketBuilder passengers(Passenger[] passengers) {
        this.passengers = passengers;
        return this;
    }

    public TicketBuilder totalFare(double totalFare) {
        this.totalFare = totalFare;
        return this;
    }

    public TicketBuilder bookingDate(Date bookingDate) {
        this.bookingDate = bookingDate;
        return this;
    }

    public TicketBuilder bus(Bus bus) {
        this.bus = bus;
        return this;
    }

    public TicketBuilder status(BookingStatus status) {
        this.status = status;
        return this;
    }

    public TicketBuilder travelDate(Date travelDate) {
        this.travelDate = travelDate;
        return this;
    }

    public Ticket build() {
        return new Ticket(
                ticketId,
                userId,
                busNo,
                seats,
                passengers,
                totalFare,
                bookingDate,
                bus,
                status,
                travelDate
        );
    }
}
