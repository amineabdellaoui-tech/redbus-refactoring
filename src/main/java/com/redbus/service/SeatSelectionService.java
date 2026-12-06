
package com.redbus.service;

import com.redbus.model.Bus;
import com.redbus.model.Seat;

import java.util.Scanner;

public class SeatSelectionService {

    private final Scanner sc;

    public SeatSelectionService(Scanner sc) {
        this.sc = sc;
    }

    public Seat[] selectSeats(Bus selectedBus, int numTickets) {
        Seat[] selectedSeats = new Seat[numTickets];

        System.out.println("Enter seat numbers one by one:");

        for (int i = 0; i < numTickets; i++) {
            System.out.print("Seat number " + (i + 1) + ": ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid seat number input. Aborting seat selection.");
                sc.next();
                return null;
            }

            int seatNo = sc.nextInt();

            if (seatNo < 1 || seatNo > selectedBus.getSeats().length) {
                System.out.println("Invalid seat number: " + seatNo
                        + ". Must be between 1 and "
                        + selectedBus.getSeats().length + ".");
                i--;
                continue;
            }

            if (!selectedBus.getSeats()[seatNo - 1].isBooked()) {
                selectedBus.getSeats()[seatNo - 1].setBooked(true);
                selectedSeats[i] = new Seat(seatNo, selectedBus.getBusType());
            } else {
                System.out.println("Seat " + seatNo
                        + " is already booked. Please select a valid seat number.");
                i--;
            }
        }

        sc.nextLine();
        return selectedSeats;
    }
}
