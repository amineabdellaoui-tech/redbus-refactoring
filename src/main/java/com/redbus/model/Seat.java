package com.redbus.model;

public class Seat {
    private final int seatNo;
    private final String seatType;
    private boolean booked;

    public Seat(int seatNo, String seatType) {
        this.seatNo = seatNo;
        this.seatType = seatType;
    }

    public int getSeatNumber() {
        return seatNo;
    }

    public String getSeatType() {
        return seatType;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }
}
