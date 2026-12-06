package com.redbus.payment;

// old UPI simulation (wait/notify), used by UpiPayment
public class UpiGatewaySimulator {

    private final double amount;
    private final String upiId;
    private boolean requested;
    private boolean paid;

    public UpiGatewaySimulator(double amount, String upiId) {
        this.amount = amount;
        this.upiId = upiId;
    }

    public synchronized void put() throws InterruptedException {
        while (requested) {
            wait();
        }
        System.out.println("Requested : " + requested);
        requested = true;
        notifyAll();
    }

    public synchronized void get() throws InterruptedException {
        while (!requested) {
            wait();
        }
        System.out.println("Request Accepted");
        process();
        requested = false;
        notifyAll();
    }

    private void process() {
        if (upiId != null && upiId.contains("@")) {
            paid = true;
            System.out.println("UPI payment of Rs. " + amount + " successful!");
        } else {
            System.out.println("Invalid UPI ID!");
        }
    }

    public synchronized boolean isPaid() {
        return paid;
    }
}
