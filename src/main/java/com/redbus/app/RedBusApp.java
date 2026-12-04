package com.redbus.app;

import com.redbus.exception.BusException;
import com.redbus.model.BusBuilder;
import com.redbus.model.BusType;
import com.redbus.model.User;
import com.redbus.repository.BusRepository;
import com.redbus.repository.InMemoryBusRepository;
import com.redbus.repository.InMemoryUserRepository;
import com.redbus.repository.UserRepository;
import com.redbus.service.AdminService;
import com.redbus.service.AdminSession;
import com.redbus.service.AuthService;
import com.redbus.service.BookingFacade;
import com.redbus.service.FleetAdminService;
import com.redbus.service.SecuredAdminService;
import com.redbus.ui.AdminConsole;
import com.redbus.ui.ConsoleMenu;
import com.redbus.ui.UserAuthConsole;
import java.util.Date;
import java.util.Scanner;

// creates and connects all the objects
public class RedBusApp {

    // same limits as the old arrays
    private static final int MAX_BUSES = 2;
    private static final int MAX_USERS = 2;
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASSWORD = "admin";

    public static void main(String[] args) throws BusException {
        Scanner in = new Scanner(System.in);
        BusRepository buses = new InMemoryBusRepository(MAX_BUSES);
        UserRepository users = new InMemoryUserRepository(MAX_USERS);
        loadSampleData(buses, users);

        AdminSession adminSession = new AdminSession(ADMIN_USER, ADMIN_PASSWORD);
        AdminService adminService = new SecuredAdminService(new FleetAdminService(buses, users), adminSession);
        AdminConsole adminConsole = new AdminConsole(in, adminSession, adminService);

        AuthService auth = new AuthService(users);
        BookingFacade booking = new BookingFacade(buses, in);
        UserAuthConsole userConsole = new UserAuthConsole(in, auth, booking);

        mainMenu(in, adminConsole, userConsole).run();
    }

    static ConsoleMenu mainMenu(Scanner in, AdminConsole adminConsole, UserAuthConsole userConsole) {
        return new ConsoleMenu(in, RedBusApp::printBanner, "Invalid choice. Please enter a number between 1 and 3.")
                .option(1, "Admin Login", adminConsole::start)
                .option(2, "User Menu", userConsole::run)
                .exitOption(3, "Exit", () -> System.out.println("Exiting..."));
    }

    private static void printBanner() {
        System.out.println("\n========================================");
        System.out.println("        ONLINE BUS BOOKING SYSTEM");
        System.out.println("========================================");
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
}
