package com.association.assofin.role.entity;

import com.association.assofin.permission.entity.Permission;
import com.association.assofin.shared.persistence.AuditableEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * One grant: a permission given to a role. Created and removed only through {@link Role}, which
 * owns the collection, so the constructor is package-private.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // for JPA only
@Entity
@Table(
        name = "role_permission",
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_role_permission_role_permission",
                        columnNames = {"role_id", "permission_id"}),
        indexes = @Index(name = "idx_role_permission_permission_id", columnList = "permission_id"))
public class RolePermission extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "role_permission_seq")
    @SequenceGenerator(name = "role_permission_seq", sequenceName = "role_permission_seq", allocationSize = 50)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "role_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_role_permission_role"))
    @JsonIgnore
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "permission_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_role_permission_permission"))
    private Permission permission;

    RolePermission(Role role, Permission permission) {
        this.role = Objects.requireNonNull(role, "role");
        this.permission = Objects.requireNonNull(permission, "permission");
    }

    /** Identity-based: equal only when both are saved with the same id. See {@link Role#equals}. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RolePermission other)) return false;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return RolePermission.class.hashCode();
    }
}
