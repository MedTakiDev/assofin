package com.association.assofin.shared.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.permission.repository.PermissionRepository;
import com.association.assofin.role.entity.Role;
import com.association.assofin.role.permissions.RolePermissions;
import com.association.assofin.role.repository.RoleRepository;
import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import jakarta.servlet.http.Cookie;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * BUG-04: the principal is an {@link AuthenticatedUser}, not the JPA entity, and a valid token stops
 * working as soon as its user is disabled, locked or deleted (the user is loaded on every request).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class JwtAuthenticationFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthCookieProperties authCookieProperties;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private String email;
    private Cookie token;

    /**
     * A fresh member with a role of their own holding only role:read (so GET /roles is allowed), and a
     * valid token for them. Not ADMIN: other tests count the admins.
     */
    @BeforeEach
    void aMemberWithAValidToken() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        email = "bug04-" + suffix + "@example.org";
        Long roleId = transactionTemplate.execute(status -> {
            Role role = Role.named("BUG04_" + suffix.toUpperCase());
            role.grantPermissions(permissionRepository.findByNameIn(Set.of(RolePermissions.Names.READ)));
            return roleRepository.save(role).getId();
        });
        jdbc.update(
                "insert into users (id, email, password, enabled, account_locked, role_id, version, created_at)"
                        + " values (nextval('users_seq'), ?, '{bcrypt}x', true, false, ?, 0, now())",
                email,
                roleId);
        token = new Cookie(
                authCookieProperties.name(), jwtService.generateToken(userDetailsService.loadUserByUsername(email)));
    }

    @Test
    void theTokenAuthenticatesTheMember() throws Exception {
        mockMvc.perform(get("/roles").cookie(token)).andExpect(status().isOk());
    }

    @Test
    void thePrincipalIsAnImmutableSnapshotWithoutThePasswordInItsText() {
        var principal = userDetailsService.loadUserByUsername(email);

        assertThat(principal).isInstanceOf(AuthenticatedUser.class);
        assertThat(principal.getAuthorities()).isUnmodifiable();
        assertThat(principal.toString()).contains(email).doesNotContain("{bcrypt}");
    }

    @Test
    void aDisabledMemberIsRefusedAtTheNextRequest() throws Exception {
        jdbc.update("update users set enabled = false where email = ?", email);

        mockMvc.perform(get("/roles").cookie(token)).andExpect(status().isUnauthorized());
    }

    @Test
    void aLockedMemberIsRefusedAtTheNextRequest() throws Exception {
        jdbc.update("update users set account_locked = true where email = ?", email);

        mockMvc.perform(get("/roles").cookie(token)).andExpect(status().isUnauthorized());
    }

    @Test
    void aDeletedMemberIsRefusedAtTheNextRequest() throws Exception {
        jdbc.update("delete from users where email = ?", email);

        mockMvc.perform(get("/roles").cookie(token)).andExpect(status().isUnauthorized());
    }
}
