
package com.redbus.service;

import com.redbus.payment.PaymentMethod;
import com.redbus.payment.UpiPayment;

import java.util.Scanner;

public class PaymentService {

    private final Scanner sc;

    public PaymentService(Scanner sc) {
        this.sc = sc;
    }

    public void processPayment(double totalFare) {
        System.out.println("Choose Payment Option : ");
        System.out.println("1. Upi Payment");

        int paymentOption = sc.nextInt();

        switch (paymentOption) {
            case 1:
                System.out.println("Enter Upi Id");
                String upiId = sc.next();

                if (upiId.contains("@")) {
                    PaymentMethod payment = new UpiPayment(upiId);
                    payment.pay(totalFare);
                } else {
                    System.out.println("Invalid Upi Id");
                }
                break;

            default:
                break;
        }
    }
}
