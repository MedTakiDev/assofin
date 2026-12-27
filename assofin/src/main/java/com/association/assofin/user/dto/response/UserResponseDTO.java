package com.association.assofin.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

/**
 * An account as an administrator sees it, the body of {@code POST /users}. Plain values only: never
 * the entity, so the password hash and the audit columns can't leak (BUG-05). {@code role} is the
 * role's name.
 */
@Schema(name = "User")
public record UserResponseDTO(
        long id,
        String email,
        @Nullable String firstname,
        @Nullable String lastname,
        String role,
        boolean enabled,
        Instant createdAt) {}
