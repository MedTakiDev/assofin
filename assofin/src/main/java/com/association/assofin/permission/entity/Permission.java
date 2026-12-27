package com.association.assofin.permission.entity;

import com.association.assofin.shared.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A permission name such as {@code role::read}, synced from the code at startup.
 *
 * <p>Equality uses the {@link #name}: it is unique, set once and never changes, so it is valid before
 * the entity is saved and stays the same after. No back-reference to RolePermission: nothing reads
 * it, and it made {@code permission} depend on {@code role} (a package cycle).
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // for JPA only
@Entity
@Table(name = "permission", uniqueConstraints = @UniqueConstraint(name = "uk_permission_name", columnNames = "name"))
public class Permission extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "permission_seq")
    @SequenceGenerator(name = "permission_seq", sequenceName = "permission_seq", allocationSize = 50)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String name;

    private Permission(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public static Permission named(String name) {
        return new Permission(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        // instanceof, not getClass(): a Hibernate proxy is a subclass. Getters, not fields: a
        // proxy's own fields are empty until it is initialized.
        if (!(o instanceof Permission other)) return false;
        return getName() != null && getName().equals(other.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getName());
    }
}
