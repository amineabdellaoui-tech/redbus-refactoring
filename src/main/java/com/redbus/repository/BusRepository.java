package com.redbus.repository;

import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface BusRepository {

    void add(Bus bus) throws BusException;

    boolean remove(String busNo);

    Optional<Bus> findById(String busNo);

    List<Bus> findAll();

    List<Bus> findByRoute(String source, String destination, Date date);

    int count();

    int capacity();

    default boolean isFull() {
        return count() >= capacity();
    }
}
