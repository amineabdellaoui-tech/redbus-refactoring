package com.redbus.ui;

import com.redbus.exception.ValidationException;
import com.redbus.model.User;
import com.redbus.service.AuthService;
import com.redbus.service.BookingService;
import java.util.Optional;
import java.util.Scanner;

public class UserAuthConsole {

    private final Scanner in;
    private final AuthService auth;
    private final BookingService booking;

    public UserAuthConsole(Scanner in, AuthService auth, BookingService booking) {
        this.in = in;
        this.auth = auth;
        this.booking = booking;
    }

    public void run() {
        while (true) {
            int choice = readChoice();
            if (choice == 1) {
                login();
            } else if (choice == 2) {
                register();
            } else if (choice == 3) {
                return;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private int readChoice() {
        while (true) {
            System.out.println("\n--- User Auth Menu ---");
            System.out.println("1. User Login");
            System.out.println("2. User Registration");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            if (!in.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                in.next();
                continue;
            }
            int choice = in.nextInt();
            in.nextLine();
            return choice;
        }
    }

    private void login() {
        System.out.println("Enter UserName: ");
        String userName = in.nextLine();
        System.out.print("Enter Password: ");
        String password = in.nextLine();

        Optional<User> user;
        try {
            user = auth.login(userName, password);
        } catch (ValidationException e) {
            System.out.println(e.getMessage());
            System.out.println("Login aborted due to empty fields.");
            return;
        }

        if (user.isEmpty()) {
            System.out.println("Invalid Credentials.");
            System.out.println("Try Again Later ...");
            return;
        }
        System.out.println("You Are Logged In Successfully!");
        printProfile(user.get());
        booking.openSession(user.get());
        auth.logout();
    }

    private void register() {
        if (!auth.canRegister()) {
            System.out.println("User registration limit reached (Max " + auth.maxUsers() + " users).");
            return;
        }
        // old reading order kept (known bug)
        System.out.print("Enter UserName: ");
        in.nextLine();
        String userName = in.nextLine();
        System.out.print("Enter Password: ");
        String password = in.next();
        System.out.print("Enter UserId: ");
        String userId = in.next();
        System.out.print("Enter Email: ");
        String email = in.next();
        System.out.print("Enter Phone (10 digits): ");
        String phone = in.next();
        in.nextLine();

        try {
            auth.register(userName, password, userId, email, phone);
            System.out.println("Register Successfully!");
        } catch (ValidationException e) {
            System.out.println(e.getMessage());
        }
    }

    private void printProfile(User user) {
        System.out.println("User ID: " + user.getUserId());
        System.out.println("Name: " + user.getUserName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Phone: " + user.getPhoneNum());
        System.out.println("-----------------------------");
    }
}
