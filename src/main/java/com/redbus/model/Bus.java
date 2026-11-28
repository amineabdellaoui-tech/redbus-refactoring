package com.redbus.model;

import com.redbus.pricing.FarePolicy;
import com.redbus.pricing.PerKmFare;
import java.util.Date;

public abstract class Bus {
    private final String busNo;
    private final BusType type;
    private final int totalSeats;
    private final Seat[] seats;
    private final FarePolicy farePolicy;
    private String driverName;
    private String source;
    private String destination;
    private Date departureDate;
    private int departureTimeHour;
    private int departureTimeMin;
    private int availableSeats;
    private int km;

    protected Bus(BusType type, String busNo, String driverName, String source, String destination,
                  int departureTimeHour, int departureTimeMin, int availableSeats, int totalSeats, int km,
                  Seat[] seats, Date departureDate) {
        this.type = type;
        this.busNo = busNo;
        this.driverName = driverName;
        this.source = source;
        this.destination = destination;
        this.departureTimeHour = departureTimeHour;
        this.departureTimeMin = departureTimeMin;
        this.availableSeats = availableSeats;
        this.totalSeats = totalSeats;
        this.km = km;
        this.seats = seats;
        this.departureDate = departureDate;
        this.farePolicy = new PerKmFare(type.getDefaultRatePerKm());
    }

    public final double calculateFare(int numberOfSeats) {
        return farePolicy.farePerSeat(km) * numberOfSeats;
    }

    public void reserveSeats(int n) {
        availableSeats -= n;
    }

    public void releaseSeats(int n) {
        availableSeats += n;
    }

    public void resetAvailableSeats() {
        availableSeats = totalSeats;
    }

    public void updateSchedule(String driverName, String source, String destination,
                               Date departureDate, int hour, int min, int km) {
        this.driverName = driverName;
        this.source = source;
        this.destination = destination;
        this.departureDate = departureDate;
        this.departureTimeHour = hour;
        this.departureTimeMin = min;
        this.km = km;
    }

    public void adminViewAllBus() {
        System.out.println("Bus No: " + busNo + " Driver : " + driverName +
                "\tBus Type: " + getBusType() +
                "\tSource: " + source +
                "\tDestination: " + destination +
                "\n\tDeparture Time: " + departureTimeHour + " : " + departureTimeMin +
                "\tBooked Seats: " + getBookedSeats() +
                "\tAvailable Seats: " + availableSeats +
                "\tTotal Seats: " + totalSeats +
                "\nPer Seat Ticket Price: " + calculateFare(1) +
                "\tTotal Amount Recieved for today's collection: " + calculateFare(getBookedSeats()));
    }

    public final void show() {
        System.out.println("Bus No: " + busNo +
                "\tBus Type: " + getBusType() +
                "\tSource: " + source +
                "\tDestination: " + destination +
                "\n\tDeparture Time: " + departureTimeHour + " : " + departureTimeMin +
                "\tAvailable Seats: " + availableSeats +
                "\tTotal Seats: " + totalSeats + "\n ");
    }

    public void showDetails() {
        System.out.println("Available Seats Map (Dummy):");
        for (Seat seat : seats) {
            if (!seat.isBooked()) {
                if (seat.getSeatNumber() % 3 == 0) {
                    System.out.print(seat.getSeatNumber() + "W ");
                } else {
                    System.out.print(seat.getSeatNumber() + " ");
                }
            }
        }
        System.out.println();
    }

    public String getBusNo() { return busNo; }
    public BusType getType() { return type; }
    public String getBusType() { return type.getLabel(); }
    public String getDriverName() { return driverName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public Date getDepartureDate() { return departureDate; }
    public int getDepartureTimeHour() { return departureTimeHour; }
    public int getDepartureTimeMin() { return departureTimeMin; }
    public int getAvailableSeats() { return availableSeats; }
    public int getTotalSeats() { return totalSeats; }
    public int getBookedSeats() { return totalSeats - availableSeats; }
    public int getKm() { return km; }

    // copy of the array, same Seat objects
    public Seat[] getSeats() { return seats.clone(); }
}
