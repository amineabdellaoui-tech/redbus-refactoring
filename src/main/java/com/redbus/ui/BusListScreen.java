package com.redbus.ui;

import com.redbus.model.Bus;
import com.redbus.service.AdminService;

// menu option 2, also shown before update and delete
public class BusListScreen implements MenuCommand {

    private final AdminService admin;
    private final BusPrinter printer = new AdminBusPrinter();

    public BusListScreen(AdminService admin) {
        this.admin = admin;
    }

    @Override
    public void execute() {
        System.out.println("\n--- View All Buses (Total: " + admin.busCount() + ") ---");
        if (admin.busCount() == 0) {
            System.out.println("No buses have been added yet.");
            return;
        }
        for (Bus bus : admin.listBuses()) {
            printer.print(bus);
        }
    }
}
