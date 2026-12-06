package com.redbus.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.TestData;
import com.redbus.exception.AccessDeniedException;
import com.redbus.exception.BusException;
import com.redbus.model.BusType;
import com.redbus.repository.InMemoryBusRepository;
import com.redbus.repository.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SecuredAdminServiceTest {

    private AdminSession session;
    private AdminService admin;

    @BeforeEach
    void setUp() {
        session = new AdminSession("admin", "secret");
        admin = new SecuredAdminService(
                new FleetAdminService(new InMemoryBusRepository(2), new InMemoryUserRepository(2)), session);
    }

    @Test
    void refusedWithoutLogin() {
        assertThrows(AccessDeniedException.class, () -> admin.listBuses());
    }

    @Test
    void wrongPasswordDoesNotOpenTheSession() {
        assertFalse(session.login("admin", "admin"));
        assertThrows(AccessDeniedException.class, () -> admin.busCount());
    }

    @Test
    void allowedAfterLogin() throws BusException {
        assertTrue(session.login("admin", "secret"));

        admin.addBus(TestData.bus("KA02", BusType.EXPRESS));
        assertEquals(1, admin.busCount());
    }

    @Test
    void refusedAgainAfterLogout() {
        session.login("admin", "secret");
        session.logout();
        assertThrows(AccessDeniedException.class, () -> admin.listBookings());
    }
}
