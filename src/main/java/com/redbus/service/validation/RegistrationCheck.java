package com.redbus.service.validation;

import com.redbus.exception.ValidationException;

// chain of responsibility: each check does its part then passes the form to the next one
public abstract class RegistrationCheck {

    private RegistrationCheck next;

    public RegistrationCheck then(RegistrationCheck next) {
        this.next = next;
        return next;
    }

    public void check(RegistrationForm form) throws ValidationException {
        validate(form);
        if (next != null) {
            next.check(form);
        }
    }

    protected abstract void validate(RegistrationForm form) throws ValidationException;
}
