package com.redbus.service.validation;

import com.redbus.exception.ValidationException;

public class PhoneCheck extends RegistrationCheck {

    @Override
    protected void validate(RegistrationForm form) throws ValidationException {
        String phone = form.getPhone();
        if (phone == null || !phone.matches("\\d{10}")) {
            throw new ValidationException(" ERROR: Phone number must be exactly 10 digits.");
        }
    }
}
