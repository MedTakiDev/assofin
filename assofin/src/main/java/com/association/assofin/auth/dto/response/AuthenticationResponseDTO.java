package com.association.assofin.auth.dto.response;

import lombok.Builder;

@Builder
/** The login response body. The tokens are never in it: they travel only in HttpOnly cookies. */
public record AuthenticationResponseDTO(String message) {}
