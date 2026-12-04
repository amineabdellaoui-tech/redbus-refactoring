package com.redbus.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.redbus.model.Bus;
import com.redbus.model.BusType;
import com.redbus.repository.InMemoryBusRepository;
import com.redbus.repository.InMemoryUserRepository;
import com.redbus.service.FleetAdminService;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// integration test: screen + service + repository together, with typed input
class AdminScreensTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream originalOut;
    private FleetAdminService admin;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        System.setOut(new PrintStream(out, true));
        admin = new FleetAdminService(new InMemoryBusRepository(2), new InMemoryUserRepository(2));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    private void addBus(String input) {
        Scanner in = new Scanner(input);
        new AddBusScreen(in, admin, new DateInput(in)).execute();
    }

    @Test
    void addScreenCreatesTheBus() {
        addBus("KA01\nRavi Kumar\nB\nPune\nGoa\n31/12/2030\n22\n15\n6\n450\n");

        Bus bus = admin.listBuses().get(0);
        assertEquals("KA01", bus.getBusNo());
        assertEquals(BusType.AC_SLEEPER, bus.getType());
        assertEquals(6, bus.getTotalSeats());
        assertEquals(2025.0, bus.calculateFare(1), 0.0001);
        assertTrue(out.toString().contains("SUCCESS: New Bus Route Added!"));
    }

    @Test
    void updateScreenChangesTheBus() {
        addBus("KA01\nRavi Kumar\nB\nPune\nGoa\n31/12/2030\n22\n15\n6\n450\n");
        Scanner in = new Scanner("KA01\ny\nSanjay\nPune\nGoa\n01/01/2031\n8\n0\n100\n");

        new UpdateBusScreen(in, admin, new BusListScreen(admin), new DateInput(in)).execute();

        Bus bus = admin.listBuses().get(0);
        assertEquals("Sanjay", bus.getDriverName());
        assertEquals(100, bus.getKm());
    }

    @Test
    void deleteScreenAsksBeforeDeleting() {
        addBus("KA01\nRavi Kumar\nB\nPune\nGoa\n31/12/2030\n22\n15\n6\n450\n");

        new DeleteBusScreen(new Scanner("KA01\nn\n"), admin, new BusListScreen(admin)).execute();
        assertEquals(1, admin.busCount());

        new DeleteBusScreen(new Scanner("KA01\ny\n"), admin, new BusListScreen(admin)).execute();
        assertEquals(0, admin.busCount());
    }
}
