package com.redbus.service;

import com.redbus.model.User;

// contract with the booking side
public interface CustomerSession {

    void openSession(User user);
}
