package com.association.assofin.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
/** The login response body. The tokens are never in it: they travel only in HttpOnly cookies. */
@Schema(name = "LoginResponse")
public record AuthenticationResponseDTO(String message) {}
