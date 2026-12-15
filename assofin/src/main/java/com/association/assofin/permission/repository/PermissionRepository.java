package com.association.assofin.permission.repository;

import com.association.assofin.permission.entity.Permission;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByName(String name);

    Optional<Permission> findById(Long id);

    Boolean existsByName(String name);

    Set<Permission> findByNameIn(Set<String> permissions);
}
