package com.redbus.model;

/**
 * State pattern: one object per booking status.
 * Each state knows which transitions are allowed.
 */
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
