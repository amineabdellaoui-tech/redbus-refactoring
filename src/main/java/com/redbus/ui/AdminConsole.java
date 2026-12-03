package com.redbus.ui;

import com.redbus.service.AdminService;
import com.redbus.service.AdminSession;
import java.util.Scanner;

// admin login + dashboard, each option is a screen (MenuCommand)
public class AdminConsole {

    private final Scanner in;
    private final AdminSession session;
    private final ConsoleMenu menu;

    public AdminConsole(Scanner in, AdminSession session, AdminService admin) {
        this.in = in;
        this.session = session;
        DateInput dateInput = new DateInput(in);
        BusListScreen busList = new BusListScreen(admin);
        this.menu = new ConsoleMenu(in, () -> System.out.println("\n--- Admin Dashboard ---"),
                "Invalid choice. Please try again.")
                .option(1, "Add New Bus Route", new AddBusScreen(in, admin, dateInput))
                .option(2, "View All Buses", busList)
                .option(3, "View All Bookings", new BookingListScreen(admin))
                .option(4, "Update Bus", new UpdateBusScreen(in, admin, busList, dateInput))
                .option(5, "delete Bus", new DeleteBusScreen(in, admin, busList))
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
}
