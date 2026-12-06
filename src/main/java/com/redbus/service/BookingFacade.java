
package com.redbus.service;

import com.redbus.model.User;
import com.redbus.repository.BusRepository;

import java.time.Clock;
import java.util.Scanner;

public class BookingFacade implements CustomerSession {

    private static final Scanner DEFAULT_INPUT = new Scanner(System.in);

    private final BookingService bookingService;

    public BookingFacade(BusRepository busRepository) {
        this(busRepository, DEFAULT_INPUT, Clock.systemDefaultZone());
    }

    public BookingFacade(BusRepository busRepository, Scanner scanner) {
        this(busRepository, scanner, Clock.systemDefaultZone());
    }

    public BookingFacade(
            BusRepository busRepository,
            Scanner scanner,
            Clock clock
    ) {
        BusSearchService busSearchService =
                new BusSearchService(busRepository);

        SeatSelectionService seatSelectionService =
                new SeatSelectionService(scanner);

        PassengerInputService passengerInputService =
                new PassengerInputService(scanner);

        PaymentService paymentService =
                new PaymentService(scanner);

        BookingTimeValidator bookingTimeValidator =
                new BookingTimeValidator(clock);

        this.bookingService = new BookingService(
                busSearchService,
                seatSelectionService,
                passengerInputService,
                paymentService,
                bookingTimeValidator,
                scanner
        );
    }

    @Override
    public void openSession(User user) {
        bookingService.openSession(user);
    }
}
