package com.redbus.service;

import com.redbus.exception.BusException;
import com.redbus.model.*;
import com.redbus.repository.BusRepository;
import com.redbus.repository.UserRepository;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Admin {
     private static final String adminUserName="admin";
     private static final String adminPass="admin";
     private final Scanner sc;
     private final BusRepository buses;
     private final UserRepository users;

    public Admin(Scanner sc, BusRepository buses, UserRepository users) {
        this.sc = sc;
        this.buses = buses;
        this.users = users;
    }

    public boolean verifyCredentials(String userName, String passWord) {
        if (userName.equals(adminUserName)) {
            if (passWord.equals(adminPass)) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void showMenu() {
        
        int choice;
        System.out.println("\n--- Admin Logged In ---");
        do{
            System.out.println("\n--- Admin Dashboard ---");
            System.out.println("1. Add New Bus Route");
            System.out.println("2. View All Buses");
            System.out.println("3. View All Bookings");
            System.out.println("4. Update Bus");
            System.out.println("5. delete Bus");
            System.out.println("6. Logout (Return to Main Menu)");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    addNewBusRoute();
                    break;
                case 2:
                    viewAllBuses();
                    break;
                case 3:
                    viewAllBookings();
                    break;
                case 4:
                    try {
                        updateBus();
                    } catch (BusException e) {
                        System.out.println("Exception ocurres while updating bus");
                    }
                    break;
                case 5:
                    try {
                        deleteBus();
                    } catch (BusException e) {
                        System.out.println("Exception ocurres while deleting bus");
                    }
                    break;
                case 6:
                    System.out.println("Logging out from Admin panel...");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        } while (true);
    }
    public void addNewBusRoute() {
        if (buses.isFull()) {
            System.out.println("Bus list is full (Maximum " + buses.capacity() + " buses allowed as per system constraint). Cannot add new busArray[i].");
            return;
        }

        System.out.println("\n--- Add New Bus Route ---");
        
        System.out.print("Enter Bus ID (e.g., MH12XY5678): ");
        String busId = sc.next();
        sc.nextLine(); 

        System.out.print("Enter Driver Name: ");
        String driverName = sc.nextLine();

        System.out.print("Enter Bus Type (e.g.,A-AC Bus, B-Ac Sleeper, C-Express, D-Normal): ");
        Character busTypechoice = sc.next().charAt(0);
        
        System.out.print("Enter Source City: ");
        sc.nextLine();
        String source = sc.nextLine();

        System.out.print("Enter Destination City: ");
        String destination = sc.nextLine();
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        formatter.setLenient(false); 

        String dateString = null;
        Date storedDate = null;

        while (true) {
            System.out.println("\nEnter a date in the format DD/MM/YYYY (e.g., 31/12/2025):");
            
            // Read the input string
            dateString = sc.nextLine();
            
            try {
                storedDate = formatter.parse(dateString);
                System.out.println("\nValid date entered!");
                break; 
                
            } catch (ParseException e) {
                System.err.println("Error: '" + dateString + "' is in a WRONG FORMAT or is an invalid date. Please use DD/MM/YYYY.");
            }
        }        
        System.out.print("Enter Departure Time (e.g., 10:00 AM): ");
        System.out.println("Enter Hour (0-23)");
        int hour = sc.nextInt();
        System.out.println("Enter Hour (0-59)");
        int min = sc.nextInt();

        // Input validation for numbers
        // double ticketPrice = 0.0;
        // System.out.print("Enter Ticket Price (e.g., 300.00): ");
        // if(sc.hasNextDouble()) {
        //     ticketPrice = sc.nextDouble();
        // }
        int totalSeats = 0;
        System.out.print("Enter Total Seat Capacity (e.g., 30): ");
        if(sc.hasNextInt()) {
            totalSeats = sc.nextInt();
        }
        int km = 0;
        System.out.print("Enter Km: ");
        if(sc.hasNextInt()) {
            km = sc.nextInt();
        }
        Bus newBus = new BusBuilder()
                .number(busId)
                .driver(driverName)
                .type(BusType.fromMenuCode(busTypechoice))
                .route(source, destination)
                .departure(storedDate, hour, min)
                .seats(totalSeats, "None")
                .distanceKm(km)
                .build();
        try {
            buses.add(newBus);
        } catch (BusException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.println("\nSUCCESS: New Bus Route Added!");
        
    }
    public void viewAllBuses() {
        System.out.println("\n--- View All Buses (Total: " + buses.count() + ") ---");
        if (buses.count() == 0) {
            System.out.println("No buses have been added yet.");
            return;
        }
        
        for (Bus bus : buses.findAll()) {
            bus.adminViewAllBus();
        }
    }
    public void viewAllBookings(){
            System.out.println("\n--- View All Bookings (Total Bus: " + buses.count() + ") ---");
            for (User user : users.findAll()) {
                    for (Ticket ticket : user.getTickets()) {
                        if(ticket!=null){
                            ticket.getSummary();
                        }
                    }
            }
    }
    public void updateBus() throws BusException{
        viewAllBuses();
        if (buses.count()>0) {
            System.out.println("Enter Bus id You want to update");
        String busNo=sc.next();
        for (Bus bus : buses.findAll()) {
            if (bus.getBusNo().equals(busNo)) {
                System.out.println("Are you sure you want to update this below bus? Y/N");
                Character choice = sc.next().charAt(0);
                bus.show();
        
                if (choice == 'Y' || choice == 'y') {
                    sc.nextLine(); // Clear leftover newline
        
                    System.out.print("Enter Driver Name: ");
                    String driverName = sc.nextLine();
        
                    System.out.print("Enter Source City: ");
                    String source = sc.nextLine();
        
                    System.out.print("Enter Destination City: ");
                    String destination = sc.nextLine();
        
                    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
                    formatter.setLenient(false);
        
                    String dateString = null;
                    Date storedDate = null;
        
                    while (true) {
                        System.out.println("\nEnter a date in the format DD/MM/YYYY (e.g., 31/12/2025):");
                        dateString = sc.nextLine();
        
                        try {
                            storedDate = formatter.parse(dateString);
                            System.out.println("\nValid date entered!");
                            break;
                        } catch (ParseException e) {
                            System.err.println(
                                "Error: '" + dateString + "' is in a WRONG FORMAT or is an invalid date. Please use DD/MM/YYYY."
                            );
                        }
                    }
        
                    System.out.println("Enter Departure Time (e.g., 10:00 AM): ");
                    System.out.println("Enter Hour (0-23)");
                    int hour = sc.nextInt();
        
                    System.out.println("Enter Min (0-59)");
                    int min = sc.nextInt();
        
                    System.out.print("Enter Km: ");
                    int km = sc.nextInt();
        
                    // Update bus
                    bus.updateSchedule(driverName, source, destination, storedDate, hour, min, km);
                    bus.resetAvailableSeats();
                    System.out.println("Bus successfully updated");
                }else{
                    break;
                }
            }
        }
        }
        
    }
    public void deleteBus() throws BusException{
        viewAllBuses();
        if(buses.count()>0){
            System.out.println("Enter Bus id You want to delete");
        String busNo=sc.next();
        for (Bus bus : buses.findAll()) {
            if (bus.getBusNo().equals(busNo)) {
                System.out.println("Are you sure you want to delete this below bus? Y/N");
                Character choice = sc.next().charAt(0);
                bus.show();
        
                if (choice == 'Y' || choice == 'y') {
                    sc.nextLine(); // Clear leftover newline
                    buses.remove(busNo);
                    System.out.println("Bus Successfully Deleted");
                }else{
                    break;
                }
            }
        }
        

        }
            }
}
