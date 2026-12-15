package com.association.assofin.user.dto.request;

import com.association.assofin.shared.security.password.ValidPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** The email is normalized (trimmed, lower-cased) by {@code User}, not here. */
public record CreateUserRequestDTO(
        @NotBlank(message = "Firstname is mandatory") String firstname,
        @NotBlank(message = "Lastname is mandatory") String lastname,

        @NotBlank(message = "Email is mandatory") @Email(message = "Email is not well formatted")
        String email,

        @NotBlank(message = "Password is mandatory") @ValidPassword
        String password,

        @NotNull(message = "Role is not set") @Positive Long roleId,
        @NotNull(message = "account enabled is mandatory") Boolean enabled) {}
