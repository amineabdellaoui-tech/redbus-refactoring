package com.redbus.service;

import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import com.redbus.model.BusSchedule;
import com.redbus.model.Ticket;
import com.redbus.model.User;
import com.redbus.repository.BusRepository;
import com.redbus.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;

public class FleetAdminService implements AdminService {

    private final BusRepository buses;
    private final UserRepository users;

    public FleetAdminService(BusRepository buses, UserRepository users) {
        this.buses = buses;
        this.users = users;
    }

    @Override
    public List<Bus> listBuses() {
        return buses.findAll();
    }

    @Override
    public int busCount() {
        return buses.count();
    }

    @Override
    public int maxBuses() {
        return buses.capacity();
    }

    @Override
    public boolean canAddBus() {
        return !buses.isFull();
    }

    @Override
    public void addBus(Bus bus) throws BusException {
        buses.add(bus);
    }

    // old behaviour: frees all the seats
    @Override
    public void updateBus(Bus bus, BusSchedule schedule) {
        bus.updateSchedule(schedule);
        bus.resetAvailableSeats();
    }

    @Override
    public void deleteBus(Bus bus) {
        buses.remove(bus);
    }

    @Override
    public List<Ticket> listBookings() {
        List<Ticket> bookings = new ArrayList<>();
        for (User user : users.findAll()) {
            for (Ticket ticket : user.getTickets()) {
                if (ticket != null) {
                    bookings.add(ticket);
                }
            }
        }
        return bookings;
    }
}
