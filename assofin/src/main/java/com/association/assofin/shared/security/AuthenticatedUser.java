package com.association.assofin.shared.security;

import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * The security principal: what Spring Security keeps in the {@code SecurityContext} for the length of
 * a request (BUG-04). An immutable snapshot built from the {@code User} entity inside a read-only
 * transaction, so nothing lazy is ever touched outside the persistence layer, and the JPA entity never
 * leaves it.
 *
 * @param id the user's id
 * @param email the login identifier, normalized
 * @param passwordHash the stored hash, needed only by the login check; never logged ({@link #toString})
 * @param authorities {@code ROLE_<role>} plus one authority per permission, e.g. {@code role:read}
 */
public record AuthenticatedUser(
        Long id,
        String email,
        @Nullable String firstname,
        @Nullable String lastname,
        String passwordHash,
        boolean enabled,
        boolean accountLocked,
        Set<GrantedAuthority> authorities)
        implements UserDetails {

    public AuthenticatedUser {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(passwordHash, "passwordHash");
        authorities = Set.copyOf(authorities);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !accountLocked;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    /** "Jane Doe", or the email when no name is known. */
    public String displayName() {
        String name = ((firstname == null ? "" : firstname) + " " + (lastname == null ? "" : lastname)).trim();
        return name.isEmpty() ? email : name;
    }

    /** Without the password hash: a principal ends up in logs and debugger views. */
    @Override
    public String toString() {
        return "AuthenticatedUser[id=" + id + ", email=" + email + ", enabled=" + enabled + ", accountLocked="
                + accountLocked + ", authorities=" + authorities + "]";
    }
}
