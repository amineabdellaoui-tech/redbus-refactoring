package com.redbus.model;

// State pattern: one object per status, each one knows its allowed transitions
interface TicketState {
    BookingStatus status();
    TicketState confirm();
    TicketState cancel();

    static TicketState of(BookingStatus status) {
        switch (status) {
            case Confirmed: return new ConfirmedState();
            case Cancelled: return new CancelledState();
            default:        return new PendingState();
        }
    }
}
