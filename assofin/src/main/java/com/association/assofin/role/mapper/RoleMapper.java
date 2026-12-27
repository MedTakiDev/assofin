package com.association.assofin.role.mapper;

import com.association.assofin.role.dto.response.RoleResponseDTO;
import com.association.assofin.role.entity.Role;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    // Single role: reads the lazy collection, so it must run inside the transaction
    public RoleResponseDTO toDto(Role role) {
        Set<String> permissions = role.getRolePermissions().stream()
                .map(rp -> rp.getPermission().getName())
                .collect(Collectors.toUnmodifiableSet()); // copy: DTO holds no Hibernate proxy

        return new RoleResponseDTO(role.getId(), role.getName(), role.isSystem(), permissions);
    }
}
