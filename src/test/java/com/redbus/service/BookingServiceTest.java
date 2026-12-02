package com.redbus.service;

import com.redbus.model.Bus;
import com.redbus.model.BusBuilder;
import com.redbus.model.BusType;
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
}
