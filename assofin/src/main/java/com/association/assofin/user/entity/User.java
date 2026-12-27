package com.association.assofin.user.entity;

import com.association.assofin.role.entity.Role;
import com.association.assofin.shared.persistence.AuditableEntity;
import jakarta.persistence.*;
import java.util.Locale;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * A member account. Not the security principal: {@code UserDetailsServiceImpl} turns it into an
 * {@code AuthenticatedUser} inside a transaction, so this entity never leaves the persistence layer
 * (BUG-04).
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // for JPA only
@Entity
@Table(
        name = "users",
        uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"),
        indexes = @Index(name = "idx_users_role_id", columnList = "role_id"))
public class User extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    @SequenceGenerator(name = "users_seq", sequenceName = "users_seq", allocationSize = 50)
    private Long id;

    /** Optimistic locking: a save based on a stale copy fails instead of overwriting newer data. */
    @Version
    private Long version;

    private String firstname;
    private String lastname;

    /** The login identifier, always stored normalized (see {@link #normalizeEmail}). */
    @Column(nullable = false, length = 320)
    private String email;

    private boolean enabled;
    private boolean accountLocked;

    @Column(nullable = false)
    private String password;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false, foreignKey = @ForeignKey(name = "fk_users_role"))
    private Role role;

    /**
     * The only way to create a user: id, version and audit dates are set by JPA, never by callers. A
     * new account is never locked. The email is normalized.
     */
    @Builder
    private User(String firstname, String lastname, String email, String password, Role role, boolean enabled) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = normalizeEmail(Objects.requireNonNull(email, "email"));
        this.password = Objects.requireNonNull(password, "password");
        this.role = Objects.requireNonNull(role, "role");
        this.enabled = enabled;
        this.accountLocked = false;
    }

    /**
     * The one place that defines when two emails are the same account: surrounding whitespace is
     * removed and letters are lower-cased ({@code " John@X.org "} becomes {@code john@x.org}). Use it
     * before every lookup by email. Returns {@code null} for {@code null}.
     */
    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    /** Identity-based, like {@code Role}: the email can change, so it isn't a stable key. */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return getId() != null && getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return User.class.hashCode();
    }
}
