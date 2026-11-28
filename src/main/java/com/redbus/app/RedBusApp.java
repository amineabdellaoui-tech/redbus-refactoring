package com.redbus.app;

import com.redbus.exception.BusException;
import com.redbus.model.BusBuilder;
import com.redbus.model.BusType;
import com.redbus.model.User;
import com.redbus.repository.BusRepository;
import com.redbus.repository.InMemoryBusRepository;
import com.redbus.repository.InMemoryUserRepository;
import com.redbus.repository.UserRepository;
import com.redbus.service.Admin;
import com.redbus.service.AuthService;
import com.redbus.service.BookingService;
import com.redbus.ui.UserAuthConsole;
import java.util.Date;
import java.util.Scanner;

public class RedBusApp {

    // same limits as the old arrays
    private static final int MAX_BUSES = 2;
    private static final int MAX_USERS = 2;

    private final Scanner sc;
    private final Admin admin;
    private final UserAuthConsole userConsole;

    public RedBusApp(Scanner sc, Admin admin, UserAuthConsole userConsole) {
        this.sc = sc;
        this.admin = admin;
        this.userConsole = userConsole;
    }

    public void startApplication() {
        while (true) {
            displayMainMenu();

            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                sc.next();
                continue;
            }
            int userChoice = sc.nextInt();
            sc.nextLine();

            switch (userChoice) {
                case 1:
                    handleAdminLogin();
                    break;
                case 2:
                    userConsole.run();
                    break;
                case 3:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 3.");
                    break;
            }
        }
    }

    private void displayMainMenu() {
        System.out.println("\n========================================");
        System.out.println("        ONLINE BUS BOOKING SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Admin Login");
        System.out.println("2. User Menu");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
    }

    private void handleAdminLogin() {
        System.out.print("Enter UserName: ");
        String userName = sc.nextLine();
        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        if (admin.verifyCredentials(userName, password)) {
            admin.showMenu();
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }

    static void loadSampleData(BusRepository buses, UserRepository users) throws BusException {
        buses.add(new BusBuilder()
                .number("123")
                .driver("Magan")
                .type(BusType.NORMAL)
                .route("a", "b")
                .departure(new Date(), 10, 30)
                .seats(30, "Normal")
                .distanceKm(300)
                .build());
        users.add(new User("a", "a", "a", "a@example.com", 1));
    }

    public static void main(String[] args) throws BusException {
        Scanner sc = new Scanner(System.in);
        BusRepository buses = new InMemoryBusRepository(MAX_BUSES);
        UserRepository users = new InMemoryUserRepository(MAX_USERS);
        loadSampleData(buses, users);

        AuthService auth = new AuthService(users);
        BookingService booking = new BookingService(buses);
        Admin admin = new Admin(sc, buses, users);
        UserAuthConsole userConsole = new UserAuthConsole(sc, auth, booking);

        new RedBusApp(sc, admin, userConsole).startApplication();
    }
}
