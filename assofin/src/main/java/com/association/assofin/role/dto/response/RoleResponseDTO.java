package com.association.assofin.role.dto.response;

import java.util.Set;
import lombok.Builder;

@Builder
public record RoleResponseDTO(Long id, String name, Set<String> permissions) {}
