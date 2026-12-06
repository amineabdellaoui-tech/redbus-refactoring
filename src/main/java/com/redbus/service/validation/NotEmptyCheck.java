package com.redbus.service.validation;

import com.redbus.exception.ValidationException;
import java.util.function.Function;

public class NotEmptyCheck extends RegistrationCheck {

    private final String fieldName;
    private final Function<RegistrationForm, String> field;

    public NotEmptyCheck(String fieldName, Function<RegistrationForm, String> field) {
        this.fieldName = fieldName;
        this.field = field;
    }

    @Override
    protected void validate(RegistrationForm form) throws ValidationException {
        String value = field.apply(form);
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("ERROR: " + fieldName + " cannot be empty.");
        }
    }
}
