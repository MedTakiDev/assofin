package com.association.assofin.shared.security.password;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.RECORD_COMPONENT;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * The one password policy of the application, for every password that gets <b>set</b> (a new user,
 * the bootstrap admin). At least {@value PasswordPolicy#MIN_LENGTH} characters and at most {@value
 * PasswordPolicy#MAX_BYTES} bytes in UTF-8, because BCrypt ignores (and Spring Security rejects)
 * anything longer.
 *
 * <p>Never put it on the login request: a login must only check the password, not the policy, so the
 * policy isn't revealed and passwords set under an older policy keep working.
 *
 * <p>{@code null} is valid here; combine with {@code @NotBlank}.
 */
@Documented
@Constraint(validatedBy = PasswordPolicyValidator.class)
@Target({FIELD, PARAMETER, RECORD_COMPONENT})
@Retention(RUNTIME)
public @interface ValidPassword {

    String message() default
            "must be at least " + PasswordPolicy.MIN_LENGTH + " characters and at most " + PasswordPolicy.MAX_BYTES
                    + " bytes";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
