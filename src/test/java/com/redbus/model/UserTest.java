package com.redbus.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.TestData;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserTest {

    private User user;
    private Bus bus;

    @BeforeEach
    void setUp() {
        user = new User("amine", "pass123", "U100", "amine@mail.com", 612345678L);
        bus = TestData.bus("KA01", BusType.EXPRESS);
    }

    @Test
    void credentialsMustMatchBoth() {
        assertTrue(user.checkCredentials("amine", "pass123"));
        assertFalse(user.checkCredentials("amine", "wrong"));
        assertFalse(user.checkCredentials("sara", "pass123"));
    }

    @Test
    void ticketsAreAddedInOrder() {
        Ticket first = ticket(1);
        Ticket second = ticket(2);

        user.addTicket(first);
        user.addTicket(second);

        assertEquals(2, user.getTicketCount());
        assertSame(first, user.getTickets()[0]);
        assertSame(second, user.getTickets()[1]);
    }

    // max 2 tickets, like in the original app
    @Test
    void thirdTicketIsRefused() {
        user.addTicket(ticket(1));
        user.addTicket(ticket(2));
        user.addTicket(ticket(3));

        assertEquals(2, user.getTicketCount());
    }

    // bug: cancelling the first ticket left an empty slot, the next booking overwrote the second one
    @Test
    void removingFirstTicketKeepsTheSecondOne() {
        Ticket first = ticket(1);
        Ticket second = ticket(2);
        Ticket third = ticket(3);
        user.addTicket(first);
        user.addTicket(second);

        user.removeTicket(first);
        user.addTicket(third);

        assertEquals(2, user.getTicketCount());
        assertSame(second, user.getTickets()[0]);
        assertSame(third, user.getTickets()[1]);
    }

    @Test
    void changingTheReturnedArrayDoesNotChangeTheUser() {
        Ticket first = ticket(1);
        user.addTicket(first);

        user.getTickets()[0] = null;

        assertSame(first, user.getTickets()[0]);
    }

    private Ticket ticket(double id) {
        Seat[] seats = {new Seat(1, "Express")};
        Passenger[] passengers = {new Passenger(20, "Amine", Gender.M)};
        return new Ticket(id, "U100", bus.getBusNo(), seats, passengers, 920, new Date(), bus,
                BookingStatus.Confirmed, bus.getDepartureDate());
    }
}
