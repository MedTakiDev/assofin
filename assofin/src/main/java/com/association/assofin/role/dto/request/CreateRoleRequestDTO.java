package com.association.assofin.role.dto.request;

import com.association.assofin.shared.security.permission.PermissionValues;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** {@code POST /roles}. {@code permissions} is required but may be empty. */
@Schema(name = "CreateRoleRequest")
public record CreateRoleRequestDTO(
        @NotBlank
        @Size(max = RoleNameRules.MAX_LENGTH)
        @Pattern(regexp = RoleNameRules.PATTERN, message = RoleNameRules.MESSAGE)
        String name,

        @PermissionValues @NotNull Set<@NotBlank String> permissions) {}
