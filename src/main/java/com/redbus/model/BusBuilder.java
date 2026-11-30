package com.redbus.model;

import com.redbus.pricing.FarePolicy;
import java.util.Date;

public class BusBuilder {
    private String busNo;
    private String driverName;
    private BusType type = BusType.NORMAL;
    private String source;
    private String destination;
    private Date departureDate;
    private int departureHour;
    private int departureMin;
    private int totalSeats;
    private String seatType = "None";
    private int km;
    private FarePolicy farePolicy;

    public BusBuilder number(String busNo) {
        this.busNo = busNo;
        return this;
    }

    public BusBuilder driver(String driverName) {
        this.driverName = driverName;
        return this;
    }

    public BusBuilder type(BusType type) {
        this.type = type;
        return this;
    }

    public BusBuilder route(String source, String destination) {
        this.source = source;
        this.destination = destination;
        return this;
    }

    public BusBuilder departure(Date date, int hour, int min) {
        this.departureDate = date;
        this.departureHour = hour;
        this.departureMin = min;
        return this;
    }

    public BusBuilder seats(int totalSeats, String seatType) {
        this.totalSeats = totalSeats;
        this.seatType = seatType;
        return this;
    }

    public BusBuilder distanceKm(int km) {
        this.km = km;
        return this;
    }

    // optional, default = price of the type
    public BusBuilder farePolicy(FarePolicy farePolicy) {
        this.farePolicy = farePolicy;
        return this;
    }

    public Bus build() {
        if (busNo == null || busNo.isBlank()) {
            throw new IllegalStateException("bus number is required");
        }
        if (type == null) {
            throw new IllegalStateException("bus type is required");
        }
        return type.create(this);
    }

    Seat[] createSeats() {
        Seat[] seats = new Seat[totalSeats];
        for (int i = 0; i < totalSeats; i++) {
            seats[i] = new Seat(i + 1, seatType);
        }
        return seats;
    }

    String getBusNo() { return busNo; }
    String getDriverName() { return driverName; }
    String getSource() { return source; }
    String getDestination() { return destination; }
    Date getDepartureDate() { return departureDate; }
    int getDepartureHour() { return departureHour; }
    int getDepartureMin() { return departureMin; }
    int getTotalSeats() { return totalSeats; }
    int getKm() { return km; }
    FarePolicy getFarePolicy() { return farePolicy; }
}
