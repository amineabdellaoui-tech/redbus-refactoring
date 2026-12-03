package com.redbus.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.TestData;
import org.junit.jupiter.api.Test;

class BusBuilderTest {

    @Test
    void eachTypeCreatesItsOwnClass() {
        assertTrue(TestData.bus("1", BusType.AC) instanceof AcBus);
        assertTrue(TestData.bus("2", BusType.AC_SLEEPER) instanceof AcSleeper);
        assertTrue(TestData.bus("3", BusType.EXPRESS) instanceof ExpressBus);
        assertTrue(TestData.bus("4", BusType.NORMAL) instanceof NormalBus);
    }

    @Test
    void builderFillsAllFields() {
        Bus bus = TestData.bus("KA02", BusType.EXPRESS);

        assertEquals("KA02", bus.getBusNo());
        assertEquals("Driver KA02", bus.getDriverName());
        assertEquals("Express", bus.getBusType());
        assertEquals("Pune", bus.getSource());
        assertEquals("Goa", bus.getDestination());
        assertEquals(TestData.day(31, 12, 2030), bus.getDepartureDate());
        assertEquals(21, bus.getDepartureTimeHour());
        assertEquals(45, bus.getDepartureTimeMin());
        assertEquals(460, bus.getKm());
        assertEquals(8, bus.getTotalSeats());
        assertEquals(8, bus.getAvailableSeats());
    }

    @Test
    void seatsAreNumberedFromOneAndFree() {
        Seat[] seats = new BusBuilder().number("X").seats(3, "Normal").build().getSeats();

        assertEquals(3, seats.length);
        for (int i = 0; i < seats.length; i++) {
            assertEquals(i + 1, seats[i].getSeatNumber());
            assertEquals("Normal", seats[i].getSeatType());
            assertFalse(seats[i].isBooked());
        }
    }

    @Test
    void defaultTypeIsNormal() {
        assertTrue(new BusBuilder().number("X").build() instanceof NormalBus);
    }

    @Test
    void busNumberIsRequired() {
        assertThrows(IllegalStateException.class, () -> new BusBuilder().type(BusType.AC).build());
    }

    @Test
    void customFarePolicyIsUsed() {
        Bus bus = new BusBuilder().number("X").distanceKm(100).farePolicy(km -> 50.0).build();

        assertEquals(150.0, bus.calculateFare(3), 0.0001);
    }
}
