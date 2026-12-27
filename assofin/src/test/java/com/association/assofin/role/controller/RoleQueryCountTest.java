package com.association.assofin.role.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.permission.repository.PermissionRepository;
import com.association.assofin.role.entity.Role;
import com.association.assofin.role.repository.RoleRepository;
import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * PER-03: the number of SQL statements of GET /roles does not grow with the page size. Before, each
 * role loaded its grants, and each grant its permission, one query at a time (N+1).
 *
 * <p>Hibernate statistics are switched on for this class only; they count every prepared statement.
 * Measured on 2026-12-24 with roles holding 8 permissions: the old one-query-per-grant code cost 12
 * statements for a page of 2 and 30 for a page of 20; with only the batch-fetch safety net, 4; now 3.
 */
@SpringBootTest(
        properties = {
            "spring.jpa.properties.hibernate.generate_statistics=true",
            "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=off"
        })
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class RoleQueryCountTest {

    /** Enough roles for full pages of 20, so the count query runs in every measured request. */
    private static final int ROLES_NEEDED = 25;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private AuthCookieProperties accessCookie;

    @BeforeEach
    void enoughRolesWithSeveralPermissions() {
        transactionTemplate.executeWithoutResult(status -> {
            var permissions = permissionRepository.findAll();
            for (long i = roleRepository.count(); i < ROLES_NEEDED; i++) {
                Role role = Role.named("QC_"
                        + UUID.randomUUID()
                                .toString()
                                .replace("-", "")
                                .substring(0, 10)
                                .toUpperCase());
                role.grantPermissions(permissions); // every role has several grants: the old N+1 multiplied
                roleRepository.save(role);
            }
        });
    }

    private long statementsOf(RequestBuilder request) throws Exception {
        Statistics statistics =
                entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        mockMvc.perform(request).andExpect(status().isOk());
        return statistics.getPrepareStatementCount();
    }

    @Test
    @WithMockUser(authorities = "role:read")
    void aPageOf20CostsTheSameStatementsAsAPageOf2() throws Exception {
        long small = statementsOf(get("/roles").param("size", "2"));
        long large = statementsOf(get("/roles").param("size", "20"));

        // ids, count, roles with grants and permissions
        assertThat(large).isEqualTo(small).isLessThanOrEqualTo(3);
    }

    @Test
    @WithMockUser(authorities = "role:read")
    void sortingDoesNotAddStatements() throws Exception {
        long byId = statementsOf(get("/roles").param("size", "20"));
        long byName = statementsOf(
                get("/roles").param("size", "20").param("sort", "name").param("direction", "desc"));

        assertThat(byName).isEqualTo(byId);
    }

    @Test
    @WithMockUser(authorities = "role:read")
    void aPagePastTheEndSkipsTheSecondQuery() throws Exception {
        long statements = statementsOf(get("/roles").param("page", "1000"));

        assertThat(statements).isLessThanOrEqualTo(2); // ids and count only
        mockMvc.perform(get("/roles").param("page", "1000"))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    /**
     * The JWT filter loads the user on every request (kept on purpose: disabling a user takes effect
     * at once). Proven here to be exactly one statement: user, role and permissions in one query.
     */
    @Test
    void anAuthenticatedRequestAddsOneStatementForTheUser() throws Exception {
        Cookie token = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "admin@test.local", "password": "test-admin-password"}
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie(accessCookie.name());

        long withCookie = statementsOf(get("/roles").param("size", "20").cookie(token));
        long listOnly =
                statementsOf(get("/roles").param("size", "20").with(user("x").authorities(() -> "role:read")));

        assertThat(withCookie).isEqualTo(listOnly + 1);
    }
}
