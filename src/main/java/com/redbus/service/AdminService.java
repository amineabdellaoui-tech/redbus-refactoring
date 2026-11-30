package com.redbus.service;

import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import com.redbus.model.BusSchedule;
import com.redbus.model.Ticket;
import java.util.List;

public interface AdminService {

    List<Bus> listBuses();

    int busCount();

    int maxBuses();

    boolean canAddBus();

    void addBus(Bus bus) throws BusException;

    void updateBus(Bus bus, BusSchedule schedule);

    void deleteBus(Bus bus);

    List<Ticket> listBookings();
}
