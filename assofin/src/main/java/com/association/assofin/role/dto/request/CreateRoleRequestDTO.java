package com.association.assofin.role.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** {@code POST /roles}. {@code permissions} is required but may be empty. */
public record CreateRoleRequestDTO(
        @NotBlank
        @Size(max = RoleNameRules.MAX_LENGTH)
        @Pattern(regexp = RoleNameRules.PATTERN, message = RoleNameRules.MESSAGE)
        String name,

        @NotNull Set<@NotBlank String> permissions) {}
