package com.association.assofin.user.entity;

import com.association.assofin.role.entity.Role;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // for JPA only
@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "users_seq")
    @SequenceGenerator(name = "users_seq", sequenceName = "users_seq", allocationSize = 50)
    private Long id;

    /** Optimistic locking: a save based on a stale copy fails instead of overwriting newer data. */
    @Version
    private Long version;

    private String firstname;
    private String lastname;
    private LocalDate birthDate;

    @Column(unique = true)
    private String email;

    private boolean enabled;
    private boolean accountLocked;
    private String password;

    private String username; // same as LDAP sAMAccountName
    private String domainName;

    @ManyToOne(fetch = FetchType.LAZY)
    private Role role;

    // Filled by JPA auditing. LocalDate -> Instant is done with the BUG-01 improvements.
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDate createdDate;

    @LastModifiedDate
    @Column(insertable = false)
    private LocalDate lastModifiedDate;

    /**
     * The only way to create a user: id, version and audit dates are set by JPA, never by callers. A
     * new account is never locked. {@code username} goes away with the LDAP fields in ARC-04.
     */
    @Builder
    private User(
            String firstname,
            String lastname,
            String email,
            String password,
            Role role,
            boolean enabled,
            String username) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = Objects.requireNonNull(email, "email");
        this.password = Objects.requireNonNull(password, "password");
        this.role = Objects.requireNonNull(role, "role");
        this.enabled = enabled;
        this.accountLocked = false;
        this.username = username;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // The role, prefixed with ROLE_ once, so hasRole("ADMIN") works
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
        // One authority per permission, for hasAuthority("role::read") and the like
        authorities.addAll(role.getRolePermissions().stream()
                .map(rolePermission -> new SimpleGrantedAuthority(
                        rolePermission.getPermission().getName()))
                .toList());
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !accountLocked;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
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
