package com.association.assofin.auth.dto.request;

import com.association.assofin.shared.logging.LogSanitizer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Login only checks that both fields are present. No format or length rules: they would reveal the
 * password policy and lock out passwords set under an older one. A wrong value simply fails with 401.
 *
 * <p>{@link #toString()} hides the password and masks the email (LOG-01): a record's generated one
 * prints every field, so a single {@code log.debug("{}", request)} would leak the credential.
 */
@Schema(name = "LoginRequest")
public record AuthenticationRequestDTO(
        @NotBlank(message = "Email is mandatory") String email,
        @NotBlank(message = "Password is mandatory") String password) {

    @Override
    public String toString() {
        return "AuthenticationRequestDTO[email=" + LogSanitizer.maskEmail(email) + ", password=***]";
    }
}
