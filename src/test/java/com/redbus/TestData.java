package com.redbus;

import com.redbus.model.Bus;
import com.redbus.model.BusBuilder;
import com.redbus.model.BusType;
import java.util.Calendar;
import java.util.Date;

public final class TestData {

    private TestData() {
    }

    public static Date day(int dayOfMonth, int month, int year) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month - 1, dayOfMonth);
        return c.getTime();
    }

    public static Bus bus(String number, BusType type) {
        return new BusBuilder()
                .number(number)
                .driver("Driver " + number)
                .type(type)
                .route("Pune", "Goa")
                .departure(day(31, 12, 2030), 21, 45)
                .seats(8, "None")
                .distanceKm(460)
                .build();
    }
}
