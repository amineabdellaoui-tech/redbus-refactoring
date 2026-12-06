package com.redbus.ui;

import com.redbus.model.Bus;
import com.redbus.service.AdminService;
import java.util.Scanner;

// update and delete had the same steps, only the action changes (template method)
public abstract class BusChangeScreen implements MenuCommand {

    protected final Scanner in;
    protected final AdminService admin;
    private final BusListScreen busList;
    private final BusPrinter printer = new ShortBusPrinter();

    protected BusChangeScreen(Scanner in, AdminService admin, BusListScreen busList) {
        this.in = in;
        this.admin = admin;
        this.busList = busList;
    }

    @Override
    public final void execute() {
        busList.execute();
        if (admin.busCount() == 0) {
            return;
        }
        System.out.println("Enter Bus id You want to " + verb());
        String busNo = in.next();
        for (Bus bus : admin.listBuses()) {
            if (!bus.getBusNo().equals(busNo)) {
                continue;
            }
            if (!confirm(bus)) {
                break;
            }
            in.nextLine();
            apply(bus);
        }
    }

    // same order as the old code: answer first, then the bus is printed
    private boolean confirm(Bus bus) {
        System.out.println("Are you sure you want to " + verb() + " this below bus? Y/N");
        char answer = in.next().charAt(0);
        printer.print(bus);
        return answer == 'Y' || answer == 'y';
    }

    protected abstract String verb();

    protected abstract void apply(Bus bus);
}
