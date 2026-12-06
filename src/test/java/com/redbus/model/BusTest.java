package com.redbus.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.TestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BusTest {

    // 460 km, prices per km from the original code: 4.5, 2, 3, 1.5
    @ParameterizedTest
    @CsvSource({"AC_SLEEPER, 2070.0", "EXPRESS, 920.0", "AC, 1380.0", "NORMAL, 690.0"})
    void fareDependsOnTypeAndDistance(String type, double expected) {
        assertEquals(expected, TestData.bus("1", BusType.valueOf(type)).calculateFare(1), 0.0001);
    }

    @Test
    void fareIsMultipliedBySeats() {
        assertEquals(1840.0, TestData.bus("2", BusType.EXPRESS).calculateFare(2), 0.0001);
    }

    @Test
    void reserveReleaseAndResetSeats() {
        Bus bus = TestData.bus("1", BusType.NORMAL);

        bus.reserveSeats(3);
        assertEquals(5, bus.getAvailableSeats());
        assertEquals(3, bus.getBookedSeats());

        bus.releaseSeats(1);
        assertEquals(6, bus.getAvailableSeats());

        bus.resetAvailableSeats();
        assertEquals(8, bus.getAvailableSeats());
    }

    @Test
    void updateScheduleChangesRouteTimeAndDistance() {
        Bus bus = TestData.bus("1", BusType.AC);

        bus.updateSchedule(new BusSchedule("New driver", "Rabat", "Fes", TestData.day(1, 1, 2031), 8, 5, 200));

        assertEquals("New driver", bus.getDriverName());
        assertEquals("Rabat", bus.getSource());
        assertEquals("Fes", bus.getDestination());
        assertEquals(TestData.day(1, 1, 2031), bus.getDepartureDate());
        assertEquals(8, bus.getDepartureTimeHour());
        assertEquals(5, bus.getDepartureTimeMin());
        assertEquals(600.0, bus.calculateFare(1), 0.0001);
    }

    @Test
    void getSeatsReturnsACopyOfTheArrayButTheSameSeats() {
        Bus bus = TestData.bus("1", BusType.AC);

        Seat[] first = bus.getSeats();
        Seat[] second = bus.getSeats();
        assertNotSame(first, second);
        assertSame(first[0], second[0]);

        first[0].setBooked(true);
        assertTrue(bus.getSeats()[0].isBooked());
    }
}
