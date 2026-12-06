package com.redbus.service;

import java.time.Clock;
import java.util.Date;

public class BookingTimeValidator {

    private static final long MILLIS_PER_HOUR = 60 * 60 * 1000;
    private static final long TWO_HOURS_IN_MILLIS = 2 * MILLIS_PER_HOUR;
    private static final long FOUR_HOURS_IN_MILLIS = 4 * MILLIS_PER_HOUR;

    private final Clock clock;

    public BookingTimeValidator(Clock clock) {
        this.clock = clock;
    }

    public boolean canBookTicket(Date finalTravelDate) {

        Date currentDate = Date.from(clock.instant());

        long diffInMillis =
                finalTravelDate.getTime() - currentDate.getTime();

        long diffInHours = diffInMillis / MILLIS_PER_HOUR;

        System.out.println("--- Booking Eligibility Check ---");
        System.out.println("Scheduled Departure: " + finalTravelDate);
        System.out.println("Current Time:        " + currentDate);
        System.out.println("Time remaining (hours): " + diffInHours);

        if (diffInMillis > TWO_HOURS_IN_MILLIS) {
            System.out.println(
                    "Verdict:  BOOKABLE (More than 2 hours to departure)");
            return true;
        } else {
            System.out.println(
                    "Verdict:  NOT BOOKABLE (Less than 2 hours or time has passed)");
            return false;
        }
    }

    public boolean ticketCancelable(Date travelDate) {

        Date currentDate = Date.from(clock.instant());

        long diffInMillis =
                travelDate.getTime() - currentDate.getTime();

        long diffInHours = diffInMillis / MILLIS_PER_HOUR;

        System.out.println(
                "Difference in hours (Travel - Current): " + diffInHours);

        if (diffInMillis > FOUR_HOURS_IN_MILLIS) {
            System.out.println(
                    "Status: CANCELABLE (Travel is more than 4 hours in the future)");
            return true;
        } else {
            System.out.println(
                    "Status: NOT CANCELABLE (Too close to travel, or travel has passed)");
            return false;
        }
    }
}
