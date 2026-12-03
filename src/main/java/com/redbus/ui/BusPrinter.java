package com.redbus.ui;

import com.redbus.model.Bus;

// template method: the order of the lines is fixed here, subclasses fill the parts that change
public abstract class BusPrinter {

    public final String format(Bus bus) {
        return header(bus)
                + "\tBus Type: " + bus.getBusType()
                + "\tSource: " + bus.getSource()
                + "\tDestination: " + bus.getDestination()
                + "\n\tDeparture Time: " + bus.getDepartureTimeHour() + " : " + bus.getDepartureTimeMin()
                + seats(bus)
                + footer(bus);
    }

    public final void print(Bus bus) {
        System.out.println(format(bus));
    }

    protected abstract String header(Bus bus);

    protected abstract String seats(Bus bus);

    protected abstract String footer(Bus bus);
}
