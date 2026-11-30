package com.redbus.service;

import com.redbus.exception.AccessDeniedException;
import com.redbus.exception.BusException;
import com.redbus.model.Bus;
import com.redbus.model.BusSchedule;
import com.redbus.model.Ticket;
import java.util.List;

// protection proxy: no admin login, no access
public class SecuredAdminService implements AdminService {

    private final AdminService target;
    private final AdminSession session;

    public SecuredAdminService(AdminService target, AdminSession session) {
        this.target = target;
        this.session = session;
    }

    private void checkAccess() {
        if (!session.isLoggedIn()) {
            throw new AccessDeniedException("Admin login required");
        }
    }

    @Override
    public List<Bus> listBuses() {
        checkAccess();
        return target.listBuses();
    }

    @Override
    public int busCount() {
        checkAccess();
        return target.busCount();
    }

    @Override
    public int maxBuses() {
        checkAccess();
        return target.maxBuses();
    }

    @Override
    public boolean canAddBus() {
        checkAccess();
        return target.canAddBus();
    }

    @Override
    public void addBus(Bus bus) throws BusException {
        checkAccess();
        target.addBus(bus);
    }

    @Override
    public void updateBus(Bus bus, BusSchedule schedule) {
        checkAccess();
        target.updateBus(bus, schedule);
    }

    @Override
    public void deleteBus(Bus bus) {
        checkAccess();
        target.deleteBus(bus);
    }

    @Override
    public List<Ticket> listBookings() {
        checkAccess();
        return target.listBookings();
    }
}
