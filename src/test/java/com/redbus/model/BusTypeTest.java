package com.redbus.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BusTypeTest {

    // one value per partition: the 4 valid letters, an unknown letter, a lowercase letter
    @ParameterizedTest
    @CsvSource({"A, AC", "B, AC_SLEEPER", "C, EXPRESS", "D, NORMAL", "Z, NORMAL", "a, NORMAL"})
    void menuLetterGivesBusType(char letter, String expected) {
        assertEquals(BusType.valueOf(expected), BusType.fromMenuCode(letter));
    }

    @Test
    void labelsAreTheOnesShownToTheUser() {
        assertEquals("AC", BusType.AC.getLabel());
        assertEquals("Ac Sleeper", BusType.AC_SLEEPER.getLabel());
        assertEquals("Express", BusType.EXPRESS.getLabel());
        assertEquals("Normal", BusType.NORMAL.getLabel());
    }
}
