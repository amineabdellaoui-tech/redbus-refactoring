package com.redbus.payment;

public interface PaymentMethod {

    String name();

    boolean pay(double amount);
}
