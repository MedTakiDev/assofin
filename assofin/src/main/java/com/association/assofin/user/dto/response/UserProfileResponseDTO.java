package com.association.assofin.user.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

/**
 * The body of {@code GET /users/me}. Only plain values: no JPA entity, so nothing lazy reaches Jackson
 * and no internal field (audit, version, grants) leaks into the API (BUG-05).
 */
@Schema(name = "UserProfile")
public record UserProfileResponseDTO(
        long id, @Nullable String firstname, @Nullable String lastname, String email, RoleSummaryDTO role) {}
