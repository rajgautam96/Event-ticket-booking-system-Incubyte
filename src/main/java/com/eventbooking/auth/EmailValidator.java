
package com.eventbooking.auth;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;

public class EmailValidator {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    private EmailValidator() {
    }

    public static boolean isValid(String email) {
        return email != null
                && VALIDATOR.validateValue(
                EmailValidationTarget.class,
                "email",
                email
        ).isEmpty();
    }

    private static class EmailValidationTarget {

        @Email
        private String email;
    }
}
