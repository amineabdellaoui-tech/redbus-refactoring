package com.redbus.model;

import java.util.Date;

public record BusSchedule(String driverName, String source, String destination,
                          Date departureDate, int hour, int minute, int km) {
}
