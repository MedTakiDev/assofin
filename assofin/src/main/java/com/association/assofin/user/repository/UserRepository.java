package com.association.assofin.user.repository;

import com.association.assofin.user.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Loads the user together with its role and the role's permissions in one query: the principal
     * ({@code AuthenticatedUser}) needs all three, for the login check and on every request (JWT filter).
     */
    @EntityGraph(attributePaths = {"role", "role.rolePermissions", "role.rolePermissions.permission"})
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    /** True when at least one user holds the role with this name (e.g. {@code "ADMIN"}). */
    boolean existsByRole_Name(String roleName);
}
