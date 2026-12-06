package com.redbus.service.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.redbus.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RegistrationCheckTest {

    private RegistrationForm form(String email, String phone) {
        return new RegistrationForm("amine", "pass", "U1", email, phone);
    }

    @Test
    void validFormGoesThroughTheWholeChain() throws ValidationException {
        RegistrationCheck chain = new EmailCheck();
        chain.then(new PhoneCheck());

        chain.check(form("amine@mail.com", "0612345678"));
    }

    @Test
    void chainStopsAtTheFirstFailingCheck() {
        RegistrationCheck chain = new EmailCheck();
        chain.then(new PhoneCheck());

        ValidationException e = assertThrows(ValidationException.class,
                () -> chain.check(form("wrong", "123")));
        assertEquals(" ERROR: Invalid Email format.", e.getMessage());
    }

    @Test
    void thenReturnsTheNextCheckSoChecksCanBeChained() {
        RegistrationCheck first = new EmailCheck();
        RegistrationCheck second = new PhoneCheck();

        assertEquals(second, first.then(second));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void blankValueIsRefused(String value) {
        NotEmptyCheck check = new NotEmptyCheck("UserName", RegistrationForm::getUserName);
        RegistrationForm form = new RegistrationForm(value, "p", "id", "a@b.com", "0612345678");

        ValidationException e = assertThrows(ValidationException.class, () -> check.check(form));
        assertEquals("ERROR: UserName cannot be empty.", e.getMessage());
    }
}
