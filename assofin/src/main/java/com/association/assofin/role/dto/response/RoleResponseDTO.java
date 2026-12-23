package com.association.assofin.role.dto.response;

import java.util.Set;
import lombok.Builder;

/** {@code system}: ADMIN or USER, which can't be renamed or deleted (BUG-10); a UI can disable those actions. */
@Builder
public record RoleResponseDTO(Long id, String name, boolean system, Set<String> permissions) {}
