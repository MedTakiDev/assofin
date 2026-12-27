package com.association.assofin.user.service;

import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.user.entity.User;
import com.association.assofin.user.repository.UserRepository;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads the principal for the login check and for the JWT filter (BUG-04). The entity is read and
 * turned into an {@link AuthenticatedUser} inside one read-only transaction: the role and permissions
 * come in the same query (entity graph on {@code findByEmail}), and nothing lazy is left for later.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    /** The login identifier is the email, compared normalized: {@code " John@X.org"} finds john@x.org. */
    @Override
    @Transactional(readOnly = true)
    public AuthenticatedUser loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository
                .findByEmail(User.normalizeEmail(username))
                .map(UserDetailsServiceImpl::toPrincipal)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    private static AuthenticatedUser toPrincipal(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        // The role, prefixed with ROLE_ once, so hasRole("ADMIN") works
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));
        // One authority per permission, for @RequiresPermission(... "role:read") and the like
        user.getRole()
                .getRolePermissions()
                .forEach(grant -> authorities.add(
                        new SimpleGrantedAuthority(grant.getPermission().getName())));

        return new AuthenticatedUser(
                user.getId(),
                user.getEmail(),
                user.getFirstname(),
                user.getLastname(),
                user.getPassword(),
                user.isEnabled(),
                user.isAccountLocked(),
                authorities);
    }
}
