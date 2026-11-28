package com.redbus.model;

import java.util.Date;

public class ExpressBus extends Bus {

    public ExpressBus(String busNo, String driverName, String source, String destination,
              int departureTimeHour, int departureTimeMin, int availableSeats, int totalSeats, int km,
              Seat[] seats, Date departureDate) {
        super(BusType.EXPRESS, busNo, driverName, source, destination, departureTimeHour, departureTimeMin,
                availableSeats, totalSeats, km, seats, departureDate);
    }
}
