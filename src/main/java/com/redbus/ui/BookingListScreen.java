package com.redbus.ui;

import com.redbus.model.Ticket;
import com.redbus.service.AdminService;

// menu option 3
public class BookingListScreen implements MenuCommand {

    private final AdminService admin;

    public BookingListScreen(AdminService admin) {
        this.admin = admin;
    }

    @Override
    public void execute() {
        System.out.println("\n--- View All Bookings (Total Bus: " + admin.busCount() + ") ---");
        for (Ticket ticket : admin.listBookings()) {
            ticket.getSummary();
        }
    }
}
