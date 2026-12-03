package com.redbus.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.redbus.TestData;
import com.redbus.model.Bus;
import com.redbus.model.BusType;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;

class BusPrinterTest {

    @Test
    void shortPrinterGivesTheSameTextAsBusShow() {
        Bus bus = TestData.bus("KA02", BusType.EXPRESS);
        PrintStream originalOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true));
        try {
            bus.show();
        } finally {
            System.setOut(originalOut);
        }

        String expected = out.toString().replace("\r\n", "\n");
        assertEquals(expected, new ShortBusPrinter().format(bus) + "\n");
    }

    @Test
    void adminPrinterShowsDriverBookedSeatsAndMoney() {
        Bus bus = TestData.bus("KA02", BusType.EXPRESS);
        bus.reserveSeats(2);

        assertEquals("Bus No: KA02 Driver : Driver KA02\tBus Type: Express\tSource: Pune\tDestination: Goa"
                + "\n\tDeparture Time: 21 : 45\tBooked Seats: 2\tAvailable Seats: 6\tTotal Seats: 8"
                + "\nPer Seat Ticket Price: 920.0\tTotal Amount Received for today's collection: 1840.0",
                new AdminBusPrinter().format(bus));
    }
}
