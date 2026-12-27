package com.association.assofin.role.dto.request;

import com.association.assofin.shared.security.permission.PermissionValues;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * {@code PATCH /roles/{id}}: a missing (null) field is left unchanged; a present field is validated
 * with the same rules as on create. {@code permissions}, when present, replaces the whole set.
 */
@Schema(name = "UpdateRoleRequest")
public record UpdateRoleRequestDTO(
        @Nullable
        @Size(min = 1, max = RoleNameRules.MAX_LENGTH)
        @Pattern(regexp = RoleNameRules.PATTERN, message = RoleNameRules.MESSAGE)
        String name,

        @PermissionValues @Nullable Set<@NotBlank String> permissions) {}
