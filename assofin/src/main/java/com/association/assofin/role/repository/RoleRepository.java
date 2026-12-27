package com.association.assofin.role.repository;

import com.association.assofin.role.entity.Role;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    /**
     * Step 1 of the role list (PER-03): one page of ids only, sorted by the Pageable. Paging a query
     * that also fetches a collection would make Hibernate page in memory, so the two are split.
     */
    @Query("select r.id from Role r")
    Page<Long> findPageOfIds(Pageable pageable);

    /** Step 2 of the role list: those roles with their grants and permissions, in one query. */
    @EntityGraph(attributePaths = {"rolePermissions", "rolePermissions.permission"})
    @Query("select r from Role r where r.id in :ids")
    List<Role> findAllWithPermissionsByIdIn(@Param("ids") Collection<Long> ids);

    @Query("select r from Role r left join fetch r.rolePermissions where r.id = :id")
    Optional<Role> findByIdWithRolePermissions(@Param("id") Long id);

    /**
     * How many users hold the role. Written in JPQL on purpose: a {@code UserRepository} call would
     * make {@code role} depend on {@code user}, which already depends on {@code role} (a cycle).
     */
    @Query("select count(u) from User u where u.role.id = :roleId")
    long countUsersWithRole(@Param("roleId") Long roleId);
}
