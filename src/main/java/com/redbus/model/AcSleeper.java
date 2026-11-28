package com.redbus.model;

import java.util.Date;

public class AcSleeper extends Bus {

    public AcSleeper(String busNo, String driverName, String source, String destination,
              int departureTimeHour, int departureTimeMin, int availableSeats, int totalSeats, int km,
              Seat[] seats, Date departureDate) {
        super(BusType.AC_SLEEPER, busNo, driverName, source, destination, departureTimeHour, departureTimeMin,
                availableSeats, totalSeats, km, seats, departureDate);
    }
}
