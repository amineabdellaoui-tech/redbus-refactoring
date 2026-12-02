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


}