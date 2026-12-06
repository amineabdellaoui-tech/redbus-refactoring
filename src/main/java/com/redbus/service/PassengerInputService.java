
package com.redbus.service;

import com.redbus.model.Gender;
import com.redbus.model.Passenger;

import java.util.Scanner;

public class PassengerInputService {

    private final Scanner sc;

    public PassengerInputService(Scanner sc) {
        this.sc = sc;
    }

    public Passenger[] collectPassengerDetails(int numTickets) {
        Passenger[] passengers = new Passenger[numTickets];

        for (int i = 0; i < numTickets; i++) {
            int age;
            String gender;
            String name;

            System.out.print("Enter Age of " + (i + 1) + " Passenger: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid age input. Aborting passenger entry.");
                sc.next();
                return null;
            }

            age = sc.nextInt();
            sc.nextLine();

            System.out.print("Enter Name of " + (i + 1) + " Passenger: ");
            name = sc.nextLine();

            System.out.print("Enter Gender (M/F/O) of " + (i + 1) + " Passenger: ");
            gender = sc.nextLine().trim().toUpperCase();

            if (!InputValidator.validateNotEmpty(name, "Passenger Name")) {
                i--;
                continue;
            }

            if (!gender.equals("M") && !gender.equals("F") && !gender.equals("O")) {
                System.out.println("Invalid gender. Please use M, F, or O.");
                i--;
                continue;
            }

            Gender passengerGender = Gender.valueOf(gender);
            passengers[i] = new Passenger(age, name, passengerGender);
        }

        return passengers;
    }
}
