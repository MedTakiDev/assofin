package com.association.assofin.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Login only checks that both fields are present. No format or length rules: they would reveal the
 * password policy and lock out passwords set under an older one. A wrong value simply fails with 401.
 */
public record AuthenticationRequestDTO(
        @NotBlank(message = "Email is mandatory") String email,
        @NotBlank(message = "Password is mandatory") String password) {}
