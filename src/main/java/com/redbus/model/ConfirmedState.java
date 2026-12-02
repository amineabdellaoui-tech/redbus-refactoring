package com.redbus.model;

class ConfirmedState implements TicketState {
    public BookingStatus status() { return BookingStatus.Confirmed; }
    public TicketState confirm()  { return this; }
    public TicketState cancel()   { return new CancelledState(); }
}