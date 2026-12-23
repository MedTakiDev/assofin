package com.association.assofin.role.repository;

import com.association.assofin.role.entity.Role;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    @Query("select r from Role r left join fetch r.rolePermissions where r.id = :id")
    Optional<Role> findByIdWithRolePermissions(@Param("id") Long id);

    /**
     * How many users hold the role. Written in JPQL on purpose: a {@code UserRepository} call would
     * make {@code role} depend on {@code user}, which already depends on {@code role} (a cycle).
     */
    @Query("select count(u) from User u where u.role.id = :roleId")
    long countUsersWithRole(@Param("roleId") Long roleId);
}
