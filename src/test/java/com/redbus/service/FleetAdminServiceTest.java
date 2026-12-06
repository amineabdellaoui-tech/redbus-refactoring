package com.redbus.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.TestData;
import com.redbus.exception.BusException;
import com.redbus.model.BookingStatus;
import com.redbus.model.Gender;
import com.redbus.model.Bus;
import com.redbus.model.BusSchedule;
import com.redbus.model.BusType;
import com.redbus.model.Passenger;
import com.redbus.model.Seat;
import com.redbus.model.Ticket;
import com.redbus.model.User;
import com.redbus.repository.InMemoryBusRepository;
import com.redbus.repository.InMemoryUserRepository;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FleetAdminServiceTest {

    private InMemoryBusRepository buses;
    private InMemoryUserRepository users;
    private FleetAdminService admin;
    private Bus bus;

    @BeforeEach
    void setUp() throws BusException {
        buses = new InMemoryBusRepository(2);
        users = new InMemoryUserRepository(2);
        admin = new FleetAdminService(buses, users);
        bus = TestData.bus("KA02", BusType.EXPRESS);
        admin.addBus(bus);
    }

    @Test
    void capacityIsVisibleToTheConsole() throws BusException {
        assertTrue(admin.canAddBus());
        admin.addBus(TestData.bus("B", BusType.AC));
        assertFalse(admin.canAddBus());
        assertEquals(2, admin.maxBuses());
    }

    @Test
    void updateChangesTheSchedule() {
        admin.updateBus(bus, new BusSchedule("Ravi", "Pune", "Goa", TestData.day(1, 1, 2031), 7, 0, 500));

        assertEquals("Ravi", bus.getDriverName());
        assertEquals(500, bus.getKm());
    }

    // bug from the original code: updating a bus freed the seats already booked
    @Test
    void updateKeepsTheBookedSeats() {
        bus.reserveSeats(2);

        admin.updateBus(bus, new BusSchedule("Ravi", "Pune", "Goa", TestData.day(1, 1, 2031), 7, 0, 500));

        assertEquals(6, bus.getAvailableSeats());
        assertEquals(2, bus.getBookedSeats());
    }

    @Test
    void deleteRemovesOnlyThatBus() {
        admin.deleteBus(bus);
        assertEquals(0, admin.busCount());
    }

    @Test
    void bookingsOfAllUsersAreListed() {
        User amine = new User("amine", "p", "U100", "amine@mail.com", 612345678L);
        User sara = new User("sara", "p", "U200", "sara@mail.com", 622222222L);
        users.add(amine);
        users.add(sara);
        amine.addTicket(ticket(1, amine));
        sara.addTicket(ticket(2, sara));
        sara.addTicket(ticket(3, sara));

        assertEquals(3, admin.listBookings().size());
    }

    private Ticket ticket(double id, User user) {
        Seat[] seats = {new Seat(1, "Express")};
        Passenger[] passengers = {new Passenger(20, user.getUserName(), Gender.M)};
        return new Ticket(id, user.getUserId(), bus.getBusNo(), seats, passengers, 920, new Date(), bus,
                BookingStatus.Confirmed, bus.getDepartureDate());
    }
}
