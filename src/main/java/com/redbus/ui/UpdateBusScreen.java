package com.redbus.ui;

import com.redbus.model.Bus;
import com.redbus.model.BusSchedule;
import com.redbus.service.AdminService;
import java.util.Date;
import java.util.Scanner;

// menu option 4
public class UpdateBusScreen extends BusChangeScreen {

    private final DateInput dateInput;

    public UpdateBusScreen(Scanner in, AdminService admin, BusListScreen busList, DateInput dateInput) {
        super(in, admin, busList);
        this.dateInput = dateInput;
    }

    @Override
    protected String verb() {
        return "update";
    }

    @Override
    protected void apply(Bus bus) {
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
