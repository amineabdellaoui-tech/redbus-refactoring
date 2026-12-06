package com.redbus.model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class PassengerTest {

    @Test
    void shouldCreatePassengerWithValidDetails() {
        Passenger passenger = new Passenger(22, "Ahmed", Gender.M);

        assertEquals(22, passenger.getAge());
        assertEquals("Ahmed", passenger.getName());
        assertEquals(Gender.M, passenger.getGender());
    }

    @Test
    void shouldAcceptAllValidGenderValues() {
        assertDoesNotThrow(() -> new Passenger(22, "Ahmed", Gender.M));
        assertDoesNotThrow(() -> new Passenger(22, "Ahmed", Gender.F));
        assertDoesNotThrow(() -> new Passenger(22, "Ahmed", Gender.O));
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(
                NullPointerException.class,
                () -> new Passenger(22, null, Gender.M)
        );
    }

    @Test
    void shouldRejectNullGender() {
        assertThrows(
                NullPointerException.class,
                () -> new Passenger(22, "Ahmed", null)
        );
    }

    @Test
    void passengerFieldsShouldBePrivateAndFinal() {
        String[] fieldNames = {"age", "name", "gender"};

        for (String fieldName : fieldNames) {
            try {
                Field field = Passenger.class.getDeclaredField(fieldName);

                assertTrue(Modifier.isPrivate(field.getModifiers()));
                assertTrue(Modifier.isFinal(field.getModifiers()));

            } catch (NoSuchFieldException e) {
                fail("Expected field does not exist: " + fieldName);
            }
        }

    }
}
