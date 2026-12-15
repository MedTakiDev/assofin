package com.association.assofin.role.dto.response;

import java.util.List;
import lombok.Builder;

@Builder
public record RolePageResponseDTO(List<RoleResponseDTO> content, int page, int size, long totalElements) {}
