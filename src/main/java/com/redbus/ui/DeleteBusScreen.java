package com.redbus.ui;

import com.redbus.model.Bus;
import com.redbus.service.AdminService;
import java.util.Scanner;

// menu option 5
public class DeleteBusScreen extends BusChangeScreen {

    public DeleteBusScreen(Scanner in, AdminService admin, BusListScreen busList) {
        super(in, admin, busList);
    }

    @Override
    protected String verb() {
        return "delete";
    }

    @Override
    protected void apply(Bus bus) {
        admin.deleteBus(bus);
        System.out.println("Bus Successfully Deleted");
    }
}
