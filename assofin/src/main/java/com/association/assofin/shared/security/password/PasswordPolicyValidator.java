package com.association.assofin.shared.security.password;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Checks {@link ValidPassword}. Never puts the password itself in a message. */
public class PasswordPolicyValidator implements ConstraintValidator<ValidPassword, String> {

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        return password == null || PasswordPolicy.isSatisfiedBy(password);
    }
}
