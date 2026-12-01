
package com.redbus.service;

import com.redbus.model.User;
import com.redbus.repository.BusRepository;

import java.util.Scanner;


public class BookingFacade implements CustomerSession {

    private final BookingService bookingService;

    public BookingFacade(BusRepository busRepository) {
        this.bookingService = new BookingService(busRepository);
    }

    public BookingFacade(BusRepository busRepository, Scanner scanner) {
        this.bookingService = new BookingService(busRepository, scanner);
    }

    @Override
    public void openSession(User user) {
        bookingService.openSession(user);
    }
}
