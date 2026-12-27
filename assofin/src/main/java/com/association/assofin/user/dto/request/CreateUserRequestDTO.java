package com.association.assofin.user.dto.request;

import com.association.assofin.shared.logging.LogSanitizer;
import com.association.assofin.shared.security.password.ValidPassword;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /users}. The limits are the columns' ({@code users} table): 255 for the
 * names, 320 for the email. The email is trimmed here, so a pasted {@code " jane@x.org "} passes
 * {@code @Email}; {@code User} then lower-cases it ({@link
 * com.association.assofin.user.entity.User#normalizeEmail}). {@link #toString()} hides the password
 * and the names and masks the email (LOG-01).
 */
@Schema(name = "CreateUserRequest")
public record CreateUserRequestDTO(
        @NotBlank(message = "Firstname is mandatory") @Size(max = 255)
        String firstname,

        @NotBlank(message = "Lastname is mandatory") @Size(max = 255)
        String lastname,

        @NotBlank(message = "Email is mandatory") @Email(message = "Email is not well formatted") @Size(max = 320)
        String email,

        @NotBlank(message = "Password is mandatory") @ValidPassword
        String password,

        @NotNull(message = "Role is not set") @Positive Long roleId,
        @NotNull(message = "account enabled is mandatory") Boolean enabled) {

    public CreateUserRequestDTO {
        email = email == null ? null : email.trim();
    }

    @Override
    public String toString() {
        return "CreateUserRequestDTO[email=" + LogSanitizer.maskEmail(email) + ", password=***, roleId=" + roleId
                + ", enabled=" + enabled + "]";
    }
}
