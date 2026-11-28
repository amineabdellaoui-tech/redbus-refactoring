package com.redbus.model;

class CancelledState implements TicketState {
    public BookingStatus status() { return BookingStatus.Cancelled; }
    public TicketState confirm()  { throw new IllegalStateException("A cancelled ticket cannot be confirmed"); }
    public TicketState cancel()   { throw new IllegalStateException("Ticket is already cancelled"); }
}
