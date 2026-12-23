package com.association.assofin.permission.repository;

import com.association.assofin.permission.entity.Permission;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByName(String name);

    Optional<Permission> findById(Long id);

    Boolean existsByName(String name);

    Set<Permission> findByNameIn(Set<String> permissions);

    /** Every permission name, in one query, without loading the entities. */
    @Query("select p.name from Permission p")
    Set<String> findAllNames();
}
