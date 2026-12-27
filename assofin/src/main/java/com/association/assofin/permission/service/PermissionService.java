package com.association.assofin.permission.service;

import com.association.assofin.permission.entity.Permission;
import com.association.assofin.permission.repository.PermissionRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only: permission rows are written only by the startup sync (PermissionInitializer). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionService {
    private final PermissionRepository permissionRepository;

    public Boolean existsByName(String name) {
        return permissionRepository.existsByName(name);
    }

    public Set<Permission> findByNameIn(Set<String> permissions) {
        return permissionRepository.findByNameIn(permissions);
    }
}
