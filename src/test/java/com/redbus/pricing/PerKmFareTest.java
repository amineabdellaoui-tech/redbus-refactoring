package com.redbus.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PerKmFareTest {

    // 0 km is the boundary
    @ParameterizedTest
    @CsvSource({"1.5, 300, 450.0", "3, 0, 0.0", "4.5, 1, 4.5"})
    void fareIsDistanceTimesRate(double rate, int km, double expected) {
        assertEquals(expected, new PerKmFare(rate).farePerSeat(km), 0.0001);
    }

    @Test
    void negativeRateIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new PerKmFare(-1));
    }
}
