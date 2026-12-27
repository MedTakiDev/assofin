package com.association.assofin.role.entity;

import com.association.assofin.permission.entity.Permission;
import com.association.assofin.shared.persistence.AuditableEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A role and its permission grants. The grants change only through {@link #replacePermissions} and
 * {@link #grantPermissions}; {@link #getRolePermissions()} is read-only.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // for JPA only
@Entity
@Table(name = "role", uniqueConstraints = @UniqueConstraint(name = "uk_role_name", columnNames = "name"))
public class Role extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "role_seq")
    @SequenceGenerator(name = "role_seq", sequenceName = "role_seq", allocationSize = 50)
    private Long id;

    @Column(nullable = false)
    private String name;

    /**
     * A role the application needs ({@code SystemRole}): created at startup, never renamed or deleted
     * through the API (BUG-10). Set only by {@link #system(String)}.
     */
    @Column(nullable = false)
    private boolean system;

    /** Optimistic locking: a save based on a stale copy fails instead of overwriting newer data. */
    @Version
    private Long version;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<RolePermission> rolePermissions = new HashSet<>();

    private Role(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    /** A role created through the API. */
    public static Role named(String name) {
        return new Role(name);
    }

    /** A role the application needs, created by the startup bootstrap. */
    public static Role system(String name) {
        Role role = new Role(name);
        role.system = true;
        return role;
    }

    public void rename(String newName) {
        this.name = Objects.requireNonNull(newName, "newName");
    }

    /** The grants of this role, read-only. Use the methods below to change them. */
    public Set<RolePermission> getRolePermissions() {
        return Collections.unmodifiableSet(rolePermissions);
    }

    /** Makes the role's permissions equal to {@code target}, touching only the rows that changed. */
    public void replacePermissions(Set<Permission> target) {
        // 1. Remove links whose permission is no longer wanted
        rolePermissions.removeIf(currentRolePermission -> !target.contains(currentRolePermission.getPermission()));

        // 2. Permissions still linked after the removal
        Set<Permission> existing =
                rolePermissions.stream().map(RolePermission::getPermission).collect(Collectors.toSet());

        // 3. Add links only for the missing ones
        target.stream()
                .filter(p -> !existing.contains(p))
                .map(p -> new RolePermission(this, p))
                .forEach(rolePermissions::add);
    }

    /**
     * Adds the given permissions that this role does not hold yet. Never removes a grant.
     *
     * <p>Used by the startup bootstrap for ADMIN: a permission added in code later reaches the admin on
     * the next start, while extra grants made by hand are left untouched.
     *
     * @return how many permissions were newly granted
     */
    public int grantPermissions(Collection<Permission> permissions) {
        Set<String> alreadyGranted = rolePermissions.stream()
                .map(rolePermission -> rolePermission.getPermission().getName())
                .collect(Collectors.toSet());

        int before = rolePermissions.size();
        permissions.stream()
                .filter(permission -> alreadyGranted.add(permission.getName()))
                .map(permission -> new RolePermission(this, permission))
                .forEach(rolePermissions::add);
        return rolePermissions.size() - before;
    }

    /**
     * Identity-based, the pattern Hibernate recommends for entities without an immutable natural key
     * (a role can be renamed): equal only when both are saved with the same id. The hash code is a
     * constant, so it doesn't change when the entity is saved and gets its id, which would otherwise
     * "lose" it inside a HashSet. Getters and instanceof keep it correct for Hibernate proxies.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Role other)) return false;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Role.class.hashCode();
    }
}
