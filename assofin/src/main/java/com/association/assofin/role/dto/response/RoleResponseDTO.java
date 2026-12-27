package com.association.assofin.role.dto.response;

import com.association.assofin.shared.security.permission.PermissionValues;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;
import lombok.Builder;

/** {@code system}: ADMIN or USER, which can't be renamed or deleted (BUG-10); a UI can disable those actions. */
@Builder
@Schema(name = "Role")
public record RoleResponseDTO(
        Long id,
        String name,
        boolean system,
        @PermissionValues Set<String> permissions) {}
