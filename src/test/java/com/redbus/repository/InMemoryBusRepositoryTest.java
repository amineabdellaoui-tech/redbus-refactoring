package com.redbus.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.TestData;
import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import com.redbus.model.BusType;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryBusRepositoryTest {

    private InMemoryBusRepository repository;
    private Bus express;

    @BeforeEach
    void setUp() throws BusException {
        repository = new InMemoryBusRepository(2);
        express = TestData.bus("KA02", BusType.EXPRESS);
        repository.add(express);
    }

    @Test
    void addAndFindById() {
        assertEquals(1, repository.count());
        assertEquals(express, repository.findById("KA02").get());
        assertFalse(repository.findById("NOPE").isPresent());
    }

    @Test
    void cannotAddMoreThanCapacity() throws BusException {
        repository.add(TestData.bus("B", BusType.AC));

        assertTrue(repository.isFull());
        assertThrows(BusException.class, () -> repository.add(TestData.bus("C", BusType.AC)));
    }

    @Test
    void removeFreesAPlace() throws BusException {
        repository.add(TestData.bus("B", BusType.AC));

        assertTrue(repository.remove(express));
        assertFalse(repository.isFull());
        repository.add(TestData.bus("C", BusType.AC));
        assertEquals(2, repository.count());
    }

    @Test
    void findByRouteIgnoresCaseAndChecksTheDay() {
        List<Bus> found = repository.findByRoute("pune", "GOA", TestData.day(31, 12, 2030));
        assertEquals(1, found.size());

        assertTrue(repository.findByRoute("Pune", "Goa", TestData.day(30, 12, 2030)).isEmpty());
        assertTrue(repository.findByRoute("Goa", "Pune", TestData.day(31, 12, 2030)).isEmpty());
    }

    @Test
    void changingTheReturnedListDoesNotChangeTheRepository() {
        repository.findAll().clear();

        assertEquals(1, repository.count());
    }
}
