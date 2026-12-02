package com.redbus.model;

class PendingState implements TicketState {
    public BookingStatus status() { return BookingStatus.Pending; }
    public TicketState confirm()  { return new ConfirmedState(); }
    public TicketState cancel()   { return new CancelledState(); }
}