package com.redbus.model;

import java.util.Date;

public class AcBus extends Bus {

    public AcBus(String busNo, String driverName, String source, String destination,
              int departureTimeHour, int departureTimeMin, int availableSeats, int totalSeats, int km,
              Seat[] seats, Date departureDate) {
        super(BusType.AC, busNo, driverName, source, destination, departureTimeHour, departureTimeMin,
                availableSeats, totalSeats, km, seats, departureDate);
    }
}
