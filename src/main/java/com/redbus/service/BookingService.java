package com.redbus.service;

import com.redbus.model.*;
import com.redbus.repository.BusRepository;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.time.Clock;
import com.redbus.ui.ConsoleMenu;
import com.redbus.model.TicketBuilder;

public class BookingService implements CustomerSession {
    // one Scanner for the whole app, two Scanners on System.in lose input
    private static final Scanner DEFAULT_INPUT = new Scanner(System.in);
    private final Scanner sc;

    private static final long MILLIS_PER_MINUTE = 60 * 1000;
    private static final long MILLIS_PER_HOUR = 60 * MILLIS_PER_MINUTE;
    private static final long TWO_HOURS_IN_MILLIS = 2 * MILLIS_PER_HOUR;
    private static final long FOUR_HOURS_IN_MILLIS = 4 * MILLIS_PER_HOUR;

    private List<Bus> searchedBuses = new ArrayList<>();
    User currentUser;

    private final List<BookingObserver> observers = new ArrayList<>();

    private final BusSearchService busSearchService;
    private final SeatSelectionService seatSelectionService;
    private final PassengerInputService passengerInputService;
    private final PaymentService paymentService;
    private final BookingTimeValidator bookingTimeValidator;

    public BookingService(BusRepository busRepository) {
        this(busRepository, DEFAULT_INPUT, Clock.systemDefaultZone());
    }

    public BookingService(BusRepository busRepository, Scanner sc) {
        this(busRepository, sc, Clock.systemDefaultZone());
    }

    // used by the tests
    public BookingService(BusRepository busRepository, Scanner sc, Clock clock) {
        this(
                new BusSearchService(busRepository),
                new SeatSelectionService(sc),
                new PassengerInputService(sc),
                new PaymentService(sc),
                new BookingTimeValidator(clock),
                sc
        );
    }

    // used by BookingFacade
    public BookingService(
            BusSearchService busSearchService,
            SeatSelectionService seatSelectionService,
            PassengerInputService passengerInputService,
            PaymentService paymentService,
            BookingTimeValidator bookingTimeValidator,
            Scanner sc
    ) {
        this.busSearchService = busSearchService;
        this.seatSelectionService = seatSelectionService;
        this.passengerInputService = passengerInputService;
        this.paymentService = paymentService;
        this.bookingTimeValidator = bookingTimeValidator;
        this.sc = sc;
    }
    @Override
    public void openSession(User user) {
        currentUser = user;
        showMenu();
    }

    private boolean validateNotEmpty(String input, String fieldName) {
        if (input == null || input.trim().isEmpty()) {
            System.out.println("ERROR: " + fieldName + " cannot be empty.");
            return false;
        }
        return true;
    }

    public void searchBus(String source, String destination, Date storedDate) {
        searchedBuses = busSearchService.searchBuses(source, destination, storedDate);
    }

    private Seat[] processSeatSelection(Bus selectedBus, int numTickets) {
        return seatSelectionService.selectSeats(selectedBus, numTickets);
    }

    private Passenger[] processPassengerDetails(int numTickets) {
        return passengerInputService.collectPassengerDetails(numTickets);
    }

    public void selectSeats(Bus selectedBus, Date storedDate)  {
        if (currentUser == null) {
            System.out.println("Error: User is not logged in to book tickets.");
            return;
        }

        selectedBus.showDetails();
        System.out.println("Enter number of tickets you want to book");

        if (!sc.hasNextInt()) {
            System.out.println(" Invalid input for ticket count. Aborting selection.");
            sc.next();
            return;
        }
        int numTickets = sc.nextInt();

        if (numTickets < 1 || numTickets > selectedBus.getAvailableSeats()) {
            System.out.println("Please Enter valid number of tickets (1 to " + selectedBus.getAvailableSeats() + ").");
            return;
        }
        sc.nextLine(); // Consume newline

        Seat[] selectedSeats = processSeatSelection(selectedBus, numTickets);
        if (selectedSeats == null) {
            System.out.println("Seat selection failed. Aborting booking.");
            return;
        }

        Passenger[] passengers = processPassengerDetails(numTickets);
        if (passengers == null) {
            System.out.println("Passenger details entry failed. Aborting booking.");
            for (Seat seat : selectedSeats) {
                if (seat != null) {
                    selectedBus.getSeats()[seat.getSeatNumber() - 1].setBooked(false);
                }
            }
            return;
        }

        double totalFare = selectedBus.calculateFare(numTickets);

        Date finalTravelDate = createFinalTravelDate(selectedBus, storedDate);
        System.out.println("Are you sure you want to book this ticket?y/n");
        Character choice = sc.next().charAt(0);

        if (choice == 'Y' || choice == 'y') {
            paymentService.processPayment(totalFare);
        } else {
            System.out.println("Sorry ticket is not booked");
            return;
        }

        Ticket resultTicket = new TicketBuilder()
                .ticketId((double)((int)(Math.random() * 90000) + 10000))
                .userId(currentUser.getUserId())
                .busNo(selectedBus.getBusNo())
                .seats(selectedSeats)
                .passengers(passengers)
                .totalFare(totalFare)
                .bookingDate(new Date())
                .bus(selectedBus)
                .status(BookingStatus.Pending)
                .travelDate(finalTravelDate)
                .build();

        resultTicket.showTicket();

        if (resultTicket.getStatus() == BookingStatus.Confirmed) {
            notifyBookingConfirmed(resultTicket);
        }

        handleTicketDownload(resultTicket);

        if (resultTicket.getStatus() == BookingStatus.Confirmed) {
            for (int j = 0; j < numTickets; j++) {
                System.out.println("Seat No: " + resultTicket.getBus().getSeats()[selectedSeats[j].getSeatNumber()-1].getSeatNumber() +
                        ", Booked: " + resultTicket.getBus().getSeats()[selectedSeats[j].getSeatNumber()-1].isBooked());
            }
        }

        selectedBus.reserveSeats(numTickets);
        currentUser.addTicket(resultTicket);

    }

    private void handleTicketDownload(Ticket resultTicket) {
        while (true) {
            System.out.println("Would You Like to Download Ticket ? Y/N : ");
            String input = sc.next().toLowerCase();
            if (input.equals("y")) {
                resultTicket.downloadTicket();
                break;
            } else if (input.equals("n")) {
                break;
            } else {
                System.out.println("Invalid input. Please enter 'Y' or 'N'.");
            }
        }
    }

    public Date createFinalTravelDate(Bus selectedBus, Date storedDate) {
        long timeOffsetMillis = (selectedBus.getDepartureTimeHour() * MILLIS_PER_HOUR) +
                (selectedBus.getDepartureTimeMin() * MILLIS_PER_MINUTE);

        long baseDateMillis = storedDate.getTime();

        long finalTravelTimeMillis = baseDateMillis + timeOffsetMillis;

        return new Date(finalTravelTimeMillis);
    }

    public boolean canBookTicket(Bus selectedBus, Date storedDate) {
        Date finalTravelDate = createFinalTravelDate(selectedBus, storedDate);
        return bookingTimeValidator.canBookTicket(finalTravelDate);
    }

    public boolean ticketCancelable(Date travelDate) {
        return bookingTimeValidator.ticketCancelable(travelDate);
    }

    private Date promptAndParseDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        formatter.setLenient(false);

        String dateString = null;
        Date storedDate = null;

        while (true) {
            System.out.println("\nEnter a date in the format DD/MM/YYYY (e.g., 31/12/2025):");

            dateString = sc.nextLine();

            try {
                storedDate = formatter.parse(dateString);
                System.out.println("\nValid date entered!");
                return storedDate;

            } catch (ParseException e) {
                System.err.println("Error: '" + dateString + "' is in a WRONG FORMAT or is an invalid date. Please use DD/MM/YYYY.");
            }
        }
    }

    private void handleSearchAndBooking() {
        System.out.print("Source : ");
        String source = sc.nextLine();
        System.out.print("Destination : ");
        String destination = sc.nextLine();

        Date storedDate = promptAndParseDate();
        searchBus(source, destination, storedDate);

        if (searchedBuses.isEmpty()) {
            System.out.println(" No buses available for this route.");
        } else {
            handleBusSelectionAndBooking(storedDate);
        }
    }

    private void handleBusSelectionAndBooking(Date storedDate) {
        while (true) {
            System.out.println("-----------------------------------------");
            System.out.println("Select the option of the bus you want to book (enter number 1 to "
                    + searchedBuses.size() + "): ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                sc.next();
                continue;
            }
            int choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            // menu starts at 1, list at 0
            int busIndex = choice - 1;

            if (busIndex >= 0 && busIndex < searchedBuses.size()) {
                Bus selectedBus = searchedBuses.get(busIndex);
                System.out.println(" You selected: ");
                selectedBus.show();

                if(canBookTicket(selectedBus, storedDate)){
                    selectSeats(selectedBus, storedDate);
                } else {
                    System.out.println("Sorry, you can't book tickets for this bus now.");
                }
                break;
            } else {
                System.out.println("Invalid selection! Please try again.");
            }
        }
    }

    private void handleCancellationLogic() {
        if(currentUser.getTicketCount()==0){
            System.out.println("No tickets Found");
            return;
        }

        currentUser.viewBookings();
        System.out.println("Enter Ticket Id of the ticket you want to cancel");

        if (!sc.hasNextDouble()) {
            System.out.println("Invalid input for Ticket ID.");
            sc.next();
            return;
        }
        double cancelTicketId = sc.nextDouble();
        sc.nextLine(); // Consume newline

        System.out.println("Are you sure you want to cancel this ticket (Y/N)?");
        String confirmationOfCancelTicket = sc.nextLine().toLowerCase().trim();

        if (!confirmationOfCancelTicket.equals("y")) {
            System.out.println("Cancellation aborted by user.");
            return;
        }

        boolean ticketFoundAndCanceled = false;

        for (int i = 0; i < currentUser.getTickets().length; i++) {
            Ticket t = currentUser.getTickets()[i];

            if(t != null && t.getTicketId() == cancelTicketId) {
                System.out.println("Found Ticket ID: " + t.getTicketId());
                System.out.println("Scheduled Travel Date: " + t.getTravelDate());

                if(ticketCancelable(t.getTravelDate())) {
                    System.out.println("Your Ticket Will be canceled...");

                    // Unbook seats
                    Seat[] cancelTicketSeats = t.getSeats();
                    for (Seat seat : cancelTicketSeats) {
                        if(seat != null) {
                            t.getBus().getSeats()[seat.getSeatNumber() - 1].setBooked(false);
                            t.getBus().releaseSeats(1);
                        }
                    }

                    currentUser.removeTicket(t);

                    System.out.println("Successfully Canceled Your Ticket!");
                    ticketFoundAndCanceled = true;
                    break;
                } else {
                    System.out.println("Your Ticket Cannot Be Canceled: Not within the cancellation window.");
                    ticketFoundAndCanceled = true;
                    break;
                }
            }
        }

        if (!ticketFoundAndCanceled) {
            System.out.println("Error: Ticket with ID " + cancelTicketId + " not found or is already canceled.");
        }
    }

    public void showMenu() {
        System.out.println("\n--- User Logged In ---");

        new ConsoleMenu(
                sc,
                () -> System.out.println("\n--- User Menu ---"),
                "Invalid choice. Please try again."
        )
                .option(
                        1,
                        "Search & Book a Bus",
                        this::handleSearchAndBooking
                )
                .option(
                        2,
                        "View My Booking Details",
                        () -> {
                            if (currentUser != null) {
                                currentUser.viewBookings();
                            }
                        }
                )
                .option(
                        3,
                        "Cancel Booking",
                        () -> {
                            if (currentUser != null) {
                                handleCancellationLogic();
                            }
                        }
                )
                .exitOption(
                        4,
                        "Logout (Return to Main Menu)",
                        () -> {
                            System.out.println("Logging out...");
                            currentUser = null;
                        }
                )
                .run();
    }

    public void addObserver(BookingObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(BookingObserver observer) {
        observers.remove(observer);
    }

    private void notifyBookingConfirmed(Ticket ticket) {
        for (BookingObserver observer : new ArrayList<>(observers)) {
            observer.onBookingConfirmed(ticket);
        }
    }
}