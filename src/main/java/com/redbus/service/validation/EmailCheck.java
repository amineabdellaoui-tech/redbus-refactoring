package com.redbus.service.validation;

import com.redbus.exception.ValidationException;

public class EmailCheck extends RegistrationCheck {

    private static final String EMAIL_PATTERN = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";

    @Override
    protected void validate(RegistrationForm form) throws ValidationException {
        String email = form.getEmail();
        if (email == null || !email.matches(EMAIL_PATTERN)) {
            throw new ValidationException(" ERROR: Invalid Email format.");
        }
    }
}
