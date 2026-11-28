package com.redbus.repository;

import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class InMemoryBusRepository implements BusRepository {

    private final List<Bus> buses = new ArrayList<>();
    private final int capacity;

    public InMemoryBusRepository(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public void add(Bus bus) throws BusException {
        if (isFull()) {
            throw new BusException("Bus list is full (max " + capacity + ")");
        }
        buses.add(bus);
    }

    @Override
    public boolean remove(String busNo) {
        boolean removed = false;
        for (int i = buses.size() - 1; i >= 0; i--) {
            if (buses.get(i).getBusNo().equals(busNo)) {
                buses.remove(i);
                removed = true;
            }
        }
        return removed;
    }

    @Override
    public Optional<Bus> findById(String busNo) {
        for (Bus bus : buses) {
            if (bus.getBusNo().equals(busNo)) {
                return Optional.of(bus);
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Bus> findAll() {
        return new ArrayList<>(buses);
    }

    @Override
    public List<Bus> findByRoute(String source, String destination, Date date) {
        SimpleDateFormat day = new SimpleDateFormat("dd/MM/yyyy");
        String wantedDay = day.format(date);
        List<Bus> result = new ArrayList<>();
        for (Bus bus : buses) {
            if (bus.getSource().equalsIgnoreCase(source)
                    && bus.getDestination().equalsIgnoreCase(destination)
                    && day.format(bus.getDepartureDate()).equals(wantedDay)) {
                result.add(bus);
            }
        }
        return result;
    }

    @Override
    public int count() {
        return buses.size();
    }

    @Override
    public int capacity() {
        return capacity;
    }
}
