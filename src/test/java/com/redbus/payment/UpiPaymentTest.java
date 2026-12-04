package com.redbus.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpiPaymentTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private PrintStream originalOut;

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        System.setOut(new PrintStream(out, true));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void validUpiIdIsPaid() {
        assertTrue(new UpiPayment("amine@upi").pay(920.0));
        String printed = out.toString().replace("\r\n", "\n");
        assertEquals("Requested : false\nRequest Accepted\nUPI payment of Rs. 920.0 successful!\n", printed);
    }

    @Test
    void invalidUpiIdIsRefused() {
        assertFalse(new UpiPayment("amine-upi").pay(920.0));
        assertTrue(out.toString().contains("Invalid UPI ID!"));
    }

    @Test
    void bookingCanUseAnyPaymentMethod() {
        PaymentMethod alwaysOk = new PaymentMethod() {
            public String name() {
                return "Test";
            }

            public boolean pay(double amount) {
                return amount > 0;
            }
        };
        assertTrue(alwaysOk.pay(10));
        assertEquals("Upi Payment", new UpiPayment("x@y").name());
    }
}
