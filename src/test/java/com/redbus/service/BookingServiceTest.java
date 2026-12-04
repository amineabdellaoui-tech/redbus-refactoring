package com.redbus.service;



import com.redbus.model.*;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.redbus.repository.InMemoryBusRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertFalse;

class BookingServiceTest {

    private static final Instant NOW =
            Instant.parse("2026-12-02T10:00:00Z");

    private static final Date TRAVEL_DAY =
            Date.from(Instant.parse("2026-12-02T00:00:00Z"));

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(NOW, ZoneOffset.UTC);

        bookingService = new BookingService(
                new InMemoryBusRepository(2),
                new Scanner(""),
                fixedClock
        );
    }

    private Bus createBus(int hour, int minute) {
        return new BusBuilder()
                .number("TEST-1")
                .type(BusType.NORMAL)
                .route("A", "B")
                .departure(TRAVEL_DAY, hour, minute)
                .seats(2, "Normal")
                .distanceKm(100)
                .build();
    }

    @ParameterizedTest
    @CsvSource({
            "11, 59, false",
            "12,  0, false",
            "12,  1, true"
    })
    void shouldApplyTwoHourBookingRule(
            int departureHour,
            int departureMinute,
            boolean expected) {

        Bus bus = createBus(departureHour, departureMinute);

        assertEquals(
                expected,
                bookingService.canBookTicket(bus, TRAVEL_DAY)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "239, false",
            "240, false",
            "241, true"
    })
    void shouldApplyFourHourCancellationRule(
            long minutesUntilDeparture,
            boolean expected) {

        Date travelDate = Date.from(
                NOW.plusSeconds(minutesUntilDeparture * 60)
        );

        assertEquals(
                expected,
                bookingService.ticketCancelable(travelDate)
        );
    }


    @Test
    void shouldNotifyObserverAfterBookingConfirmation() {
        String input = "1\n1\n20\nHousam\nM\ny\n1\nhousam@bank\nn\n";

        BookingService service = new BookingService(
                new InMemoryBusRepository(2),
                new Scanner(input),
                Clock.fixed(NOW, ZoneOffset.UTC)
        );

        User user = new User(
                "housam",
                "password",
                "user1",
                "housam@example.com",
                123456789L
        );

        service.currentUser = user;

        AtomicReference<Ticket> notifiedTicket = new AtomicReference<>();

        service.addObserver(notifiedTicket::set);

        Bus bus = createBus(15, 0);


        service.selectSeats(bus, TRAVEL_DAY);

        assertNotNull(notifiedTicket.get());
        assertSame(user.getTickets()[0], notifiedTicket.get());

        assertEquals(
                BookingStatus.Confirmed,
                notifiedTicket.get().getStatus()
        );
    }




    @Test
    void shouldNotNotifyObserverWhenBookingIsDeclined() {
        String input = "1\n1\n20\nHousam\nM\nn\n";

        BookingService service = new BookingService(
                new InMemoryBusRepository(2),
                new Scanner(input),
                Clock.fixed(NOW, ZoneOffset.UTC)
        );

        User user = new User(
                "housam",
                "password",
                "user1",
                "housam@example.com",
                123456789L
        );

        service.currentUser = user;

        AtomicReference<Ticket> notifiedTicket = new AtomicReference<>();

        service.addObserver(notifiedTicket::set);

        service.selectSeats(createBus(15, 0), TRAVEL_DAY);

        assertEquals(0, user.getTicketCount());
        assertEquals(null, notifiedTicket.get());
    }


    @Test
    void shouldRollbackSeatSelectionWhenAgeInputIsInvalid() {
        String input = "1\n1\nabc\n";

        BookingService service = new BookingService(
                new InMemoryBusRepository(2),
                new Scanner(input),
                Clock.fixed(NOW, ZoneOffset.UTC)
        );

        User user = new User(
                "housam", "password", "user1",
                "housam@example.com", 123456789L
        );

        service.currentUser = user;

        Bus bus = createBus(15, 0);

        service.selectSeats(bus, TRAVEL_DAY);

        assertFalse(bus.getSeats()[0].isBooked());
        assertEquals(0, user.getTicketCount());

    }

    @Test
    void shouldAskAgainWhenPassengerNameIsEmpty() {
        String input = "1\n1\n20\n\nM\n20\nHousam\nM\ny\n1\nhousam@bank\nn\n";
        BookingService service = new BookingService(
                new InMemoryBusRepository(2),
                new Scanner(input),
                Clock.fixed(NOW, ZoneOffset.UTC)
        );

        User user = new User(
                "housam", "password", "user1",
                "housam@example.com", 123456789L
        );

        service.currentUser = user;

        service.selectSeats(createBus(15, 0), TRAVEL_DAY);

        assertEquals(1, user.getTicketCount());

        Passenger passenger = user.getTickets()[0].getPassengers()[0];

        assertEquals("Housam", passenger.getName());
        assertEquals(20, passenger.getAge());
        assertEquals(Gender.M, passenger.getGender());


    }

    @Test
    void shouldAskAgainWhenPassengerGenderIsInvalid() {
        String input = "1\n1\n20\nHousam\nX\n20\nHousam\nM\ny\n1\nhousam@bank\nn\n";
        BookingService service = new BookingService(
                new InMemoryBusRepository(2),
                new Scanner(input),
                Clock.fixed(NOW, ZoneOffset.UTC)
        );

        User user = new User(
                "housam", "password", "user1",
                "housam@example.com", 123456789L
        );

        service.currentUser = user;

        service.selectSeats(createBus(15, 0), TRAVEL_DAY);

        assertEquals(1, user.getTicketCount());

        Passenger passenger = user.getTickets()[0].getPassengers()[0];

        assertEquals("Housam", passenger.getName());
        assertEquals(Gender.M, passenger.getGender());
    }

}
