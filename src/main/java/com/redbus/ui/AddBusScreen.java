package com.redbus.ui;

import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import com.redbus.model.BusBuilder;
import com.redbus.model.BusType;
import com.redbus.service.AdminService;
import java.util.Date;
import java.util.Scanner;

// menu option 1 of the admin dashboard
public class AddBusScreen implements MenuCommand {

    private final Scanner in;
    private final AdminService admin;
    private final DateInput dateInput;

    public AddBusScreen(Scanner in, AdminService admin, DateInput dateInput) {
        this.in = in;
        this.admin = admin;
        this.dateInput = dateInput;
    }

    @Override
    public void execute() {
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
}
