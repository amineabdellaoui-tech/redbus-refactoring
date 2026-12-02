package com.redbus.service;

import com.redbus.model.Ticket;

import java.util.List;

@FunctionalInterface
public interface BookingObserver {


    void onBookingConfirmed(Ticket ticket);

}