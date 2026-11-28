package com.redbus.model;

import java.util.Date;

public class NormalBus extends Bus {

    public NormalBus(String busNo, String driverName, String source, String destination,
              int departureTimeHour, int departureTimeMin, int availableSeats, int totalSeats, int km,
              Seat[] seats, Date departureDate) {
        super(BusType.NORMAL, busNo, driverName, source, destination, departureTimeHour, departureTimeMin,
                availableSeats, totalSeats, km, seats, departureDate);
    }
}
