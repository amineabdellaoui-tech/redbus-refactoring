package com.redbus.model;
public class Seat {
    public int seatNo;
    protected String seatType;
    public boolean isBooked = false;
    public Seat(int seatNo, String seatType){
        this.seatNo=seatNo;
        this.seatType=seatType;
    }
    int getSeatNumber() {
        return seatNo;
    }

    String getSeatType() {
        return seatType;
    }
    public void setBooked(boolean isBooked) {
        this.isBooked = isBooked;
    }
}