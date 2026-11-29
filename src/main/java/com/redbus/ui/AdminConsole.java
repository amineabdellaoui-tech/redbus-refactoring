package com.redbus.ui;

import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import com.redbus.model.BusBuilder;
import com.redbus.model.BusSchedule;
import com.redbus.model.BusType;
import com.redbus.model.Ticket;
import com.redbus.service.AdminService;
import com.redbus.service.AdminSession;
import java.util.Date;
import java.util.Scanner;

public class AdminConsole {

    private final Scanner in;
    private final AdminSession session;
    private final AdminService admin;
    private final DateInput dateInput;
    private final ConsoleMenu menu;

    public AdminConsole(Scanner in, AdminSession session, AdminService admin) {
        this.in = in;
        this.session = session;
        this.admin = admin;
        this.dateInput = new DateInput(in);
        this.menu = new ConsoleMenu(in, () -> System.out.println("\n--- Admin Dashboard ---"),
                "Invalid choice. Please try again.")
                .option(1, "Add New Bus Route", this::addBus)
                .option(2, "View All Buses", this::viewAllBuses)
                .option(3, "View All Bookings", this::viewAllBookings)
                .option(4, "Update Bus", this::updateBus)
                .option(5, "delete Bus", this::deleteBus)
                .exitOption(6, "Logout (Return to Main Menu)", this::logout);
    }

    public void start() {
        System.out.print("Enter UserName: ");
        String userName = in.nextLine();
        System.out.print("Enter Password: ");
        String password = in.nextLine();

        if (!session.login(userName, password)) {
            System.out.println("Invalid credentials. Please try again.");
            return;
        }
        System.out.println("\n--- Admin Logged In ---");
        menu.run();
    }

    private void logout() {
        System.out.println("Logging out from Admin panel...");
        session.logout();
    }

    private void addBus() {
        if (!admin.canAddBus()) {
            // original message kept
            System.out.println("Bus list is full (Maximum " + admin.maxBuses()
                    + " buses allowed as per system constraint). Cannot add new busArray[i].");
            return;
        }
        System.out.println("\n--- Add New Bus Route ---");

        System.out.print("Enter Bus ID (e.g., MH12XY5678): ");
        String busId = in.next();
        in.nextLine();
        System.out.print("Enter Driver Name: ");
        String driverName = in.nextLine();
        System.out.print("Enter Bus Type (e.g.,A-AC Bus, B-Ac Sleeper, C-Express, D-Normal): ");
        char typeCode = in.next().charAt(0);
        System.out.print("Enter Source City: ");
        in.nextLine();
        String source = in.nextLine();
        System.out.print("Enter Destination City: ");
        String destination = in.nextLine();
        Date date = dateInput.read();

        System.out.print("Enter Departure Time (e.g., 10:00 AM): ");
        System.out.println("Enter Hour (0-23)");
        int hour = in.nextInt();
        System.out.println("Enter Hour (0-59)");
        int min = in.nextInt();
        int totalSeats = 0;
        System.out.print("Enter Total Seat Capacity (e.g., 30): ");
        if (in.hasNextInt()) {
            totalSeats = in.nextInt();
        }
        int km = 0;
        System.out.print("Enter Km: ");
        if (in.hasNextInt()) {
            km = in.nextInt();
        }

        Bus bus = new BusBuilder()
                .number(busId)
                .driver(driverName)
                .type(BusType.fromMenuCode(typeCode))
                .route(source, destination)
                .departure(date, hour, min)
                .seats(totalSeats, "None")
                .distanceKm(km)
                .build();
        try {
            admin.addBus(bus);
        } catch (BusException e) {
            System.out.println(e.getMessage());
            return;
        }
        System.out.println("\nSUCCESS: New Bus Route Added!");
    }

    private void viewAllBuses() {
        System.out.println("\n--- View All Buses (Total: " + admin.busCount() + ") ---");
        if (admin.busCount() == 0) {
            System.out.println("No buses have been added yet.");
            return;
        }
        for (Bus bus : admin.listBuses()) {
            printAdminDetails(bus);
        }
    }

    private void viewAllBookings() {
        System.out.println("\n--- View All Bookings (Total Bus: " + admin.busCount() + ") ---");
        for (Ticket ticket : admin.listBookings()) {
            ticket.getSummary();
        }
    }

    private void updateBus() {
        viewAllBuses();
        if (admin.busCount() == 0) {
            return;
        }
        System.out.println("Enter Bus id You want to update");
        String busNo = in.next();
        for (Bus bus : admin.listBuses()) {
            if (!bus.getBusNo().equals(busNo)) {
                continue;
            }
            if (!confirm("Are you sure you want to update this below bus? Y/N", bus)) {
                break;
            }
            in.nextLine();
            System.out.print("Enter Driver Name: ");
            String driverName = in.nextLine();
            System.out.print("Enter Source City: ");
            String source = in.nextLine();
            System.out.print("Enter Destination City: ");
            String destination = in.nextLine();
            Date date = dateInput.read();
            System.out.println("Enter Departure Time (e.g., 10:00 AM): ");
            System.out.println("Enter Hour (0-23)");
            int hour = in.nextInt();
            System.out.println("Enter Min (0-59)");
            int min = in.nextInt();
            System.out.print("Enter Km: ");
            int km = in.nextInt();

            admin.updateBus(bus, new BusSchedule(driverName, source, destination, date, hour, min, km));
            System.out.println("Bus successfully updated");
        }
    }

    private void deleteBus() {
        viewAllBuses();
        if (admin.busCount() == 0) {
            return;
        }
        System.out.println("Enter Bus id You want to delete");
        String busNo = in.next();
        for (Bus bus : admin.listBuses()) {
            if (!bus.getBusNo().equals(busNo)) {
                continue;
            }
            if (!confirm("Are you sure you want to delete this below bus? Y/N", bus)) {
                break;
            }
            in.nextLine();
            admin.deleteBus(bus);
            System.out.println("Bus Successfully Deleted");
        }
    }

    // same order as the old code
    private boolean confirm(String question, Bus bus) {
        System.out.println(question);
        char answer = in.next().charAt(0);
        bus.show();
        return answer == 'Y' || answer == 'y';
    }

    private void printAdminDetails(Bus bus) {
        System.out.println("Bus No: " + bus.getBusNo() + " Driver : " + bus.getDriverName() +
                "\tBus Type: " + bus.getBusType() +
                "\tSource: " + bus.getSource() +
                "\tDestination: " + bus.getDestination() +
                "\n\tDeparture Time: " + bus.getDepartureTimeHour() + " : " + bus.getDepartureTimeMin() +
                "\tBooked Seats: " + bus.getBookedSeats() +
                "\tAvailable Seats: " + bus.getAvailableSeats() +
                "\tTotal Seats: " + bus.getTotalSeats() +
                "\nPer Seat Ticket Price: " + bus.calculateFare(1) +
                "\tTotal Amount Recieved for today's collection: " + bus.calculateFare(bus.getBookedSeats()));
    }
}
