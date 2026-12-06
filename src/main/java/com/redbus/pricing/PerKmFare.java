package com.redbus.pricing;

public class PerKmFare implements FarePolicy {

    private final double ratePerKm;

    public PerKmFare(double ratePerKm) {
        if (ratePerKm < 0) {
            throw new IllegalArgumentException("rate per km cannot be negative");
        }
        this.ratePerKm = ratePerKm;
    }

    @Override
    public double farePerSeat(int distanceKm) {
        return distanceKm * ratePerKm;
    }

    public double getRatePerKm() {
        return ratePerKm;
    }
}
