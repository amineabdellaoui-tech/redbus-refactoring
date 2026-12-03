package com.redbus.service;

import com.redbus.model.Bus;
import com.redbus.repository.BusRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BusSearchService {

    private final BusRepository busRepository;

    public BusSearchService(BusRepository busRepository) {
        this.busRepository = busRepository;
    }

    public List<Bus> searchBuses(String source, String destination, Date storedDate) {

        List<Bus> searchedBuses = new ArrayList<>();

        if (!InputValidator.validateNotEmpty(source, "Source")
                || !InputValidator.validateNotEmpty(destination, "Destination")) {
            System.out.println("Bus search aborted.");
            return searchedBuses;
        }

        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");

        String dateToMatch = formatter.format(storedDate);

        System.out.println("\n--- Searching for: " + source + " to "
                + destination + " on " + dateToMatch + " ---");

        for (Bus currentBus : busRepository.findAll()) {

            if (currentBus.getSource().toLowerCase().equals(source.toLowerCase())
                    && currentBus.getDestination().toLowerCase()
                    .equals(destination.toLowerCase())) {

                String busDateString = formatter.format(currentBus.getDepartureDate());

                if (busDateString.equals(dateToMatch)) {
                    searchedBuses.add(currentBus);

                    System.out.print(searchedBuses.size() + ". ");
                    currentBus.show();
                }
            }
        }

        return searchedBuses;
    }
}