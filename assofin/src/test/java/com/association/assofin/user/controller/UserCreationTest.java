package com.association.assofin.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.role.dto.request.CreateRoleRequestDTO;
import com.association.assofin.role.service.RoleService;
import com.association.assofin.user.repository.UserRepository;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Step 1.6: {@code POST /users}. Every test uses its own email, because the database is shared with
 * the other test classes. The member signing in afterwards is in {@code UserJourneyTest}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class UserCreationTest {

    private static final String PASSWORD = "Member-Password-2026";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbc;

    private static String uniqueEmail() {
        return "member-" + UUID.randomUUID() + "@test.local";
    }

    private static String body(String email, long roleId) {
        return """
                {"firstname": "Mia", "lastname": "Member", "email": "%s", "password": "%s",
                 "roleId": %d, "enabled": true}""".formatted(email, PASSWORD, roleId);
    }

    private ResultActions create(String json) throws Exception {
        return mockMvc.perform(post("/users")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private long roleId(String name) {
        return roleService.findByName(name).getId();
    }

    /** A role of its own, granting exactly these permissions. */
    private long roleGranting(String... permissions) {
        String name = "T_"
                + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
        return roleService
                .save(new CreateRoleRequestDTO(name, Set.of(permissions)))
                .id();
    }

    @Nested
    @WithMockUser(authorities = "user:create")
    class Created {

        @Test
        void answers201WithTheAccountAndNeverThePassword() throws Exception {
            String email = uniqueEmail();

            String response = create(body(" " + email.toUpperCase(Locale.ROOT) + " ", roleId("USER")))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", greaterThan(0)))
                    .andExpect(jsonPath("$.email").value(email)) // trimmed and lower-cased
                    .andExpect(jsonPath("$.firstname").value("Mia"))
                    .andExpect(jsonPath("$.lastname").value("Member"))
                    .andExpect(jsonPath("$.role").value("USER"))
                    .andExpect(jsonPath("$.enabled").value(true))
                    .andExpect(jsonPath("$.createdAt", notNullValue()))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            assertThat(response).doesNotContain(PASSWORD).doesNotContain("password");
        }

        @Test
        void storesThePasswordEncoded() throws Exception {
            String email = uniqueEmail();
            create(body(email, roleId("USER"))).andExpect(status().isCreated());

            String stored = jdbc.queryForObject("select password from users where email = ?", String.class, email);
            assertThat(stored).isNotEqualTo(PASSWORD).startsWith("{bcrypt}");
            assertThat(passwordEncoder.matches(PASSWORD, stored)).isTrue();
        }

        @Test
        void mayCreateADisabledAccount() throws Exception {
            String email = uniqueEmail();
            create(body(email, roleId("USER")).replace("\"enabled\": true", "\"enabled\": false"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.enabled").value(false));

            assertThat(userRepository.findByEmail(email).orElseThrow().isEnabled())
                    .isFalse();
        }
    }

    @Nested
    @WithMockUser(authorities = "user:create")
    class Refused {

        @Test
        void aTakenEmailIs409EvenWhenOnlyTheCaseDiffers() throws Exception {
            String email = uniqueEmail();
            create(body(email, roleId("USER"))).andExpect(status().isCreated());

            create(body(email.toUpperCase(Locale.ROOT), roleId("USER")))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("ENTITY_ALREADY_EXISTS"));
        }

        @Test
        void anUnknownRoleIs404AndNothingIsSaved() throws Exception {
            String email = uniqueEmail();
            create(body(email, 999_999))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ENTITY_NOT_FOUND"));

            assertThat(userRepository.existsByEmail(email)).isFalse();
        }

        @Test
        void anInvalidBodyIs400WithEveryFieldInError() throws Exception {
            create("""
                            {"firstname": " ", "lastname": "%s", "email": "not-an-email",
                             "password": "short", "roleId": 0}""".formatted("L".repeat(256)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath(
                            "$.errors[*].field",
                            containsInAnyOrder("firstname", "lastname", "email", "password", "roleId", "enabled")));
        }

        @Test
        void anEmailLongerThanTheColumnIs400() throws Exception {
            String email = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(63) + "."
                    + "e".repeat(63) + ".org";
            assertThat(email).hasSizeGreaterThan(320);

            create(body(email, roleId("USER")))
                    .andExpect(status().isBadRequest())
                    // @Email may refuse it too: every error is on the email, whichever rules fire.
                    .andExpect(jsonPath("$.errors[*].field", everyItem(equalTo("email"))));
        }
    }

    /** The caller may only give an account permissions they hold themselves. */
    @Nested
    class NoEscalation {

        @Test
        @WithMockUser(authorities = "user:create")
        void creatingAnAdministratorNeedsEveryPermission() throws Exception {
            String email = uniqueEmail();
            create(body(email, roleId("ADMIN")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));

            assertThat(userRepository.existsByEmail(email)).isFalse();
        }

        @Test
        @WithMockUser(authorities = "user:create")
        void aRoleGrantingAPermissionTheCallerLacksIsRefused() throws Exception {
            create(body(uniqueEmail(), roleGranting("role:read"))).andExpect(status().isForbidden());
        }

        @Test
        @WithMockUser(authorities = {"user:create", "role:read"})
        void aRoleGrantingOnlyHeldPermissionsIsAllowed() throws Exception {
            create(body(uniqueEmail(), roleGranting("role:read"))).andExpect(status().isCreated());
        }
    }

    @Nested
    class Access {

        @Test
        @WithMockUser(authorities = {"user:read", "user:update"})
        void withoutUserCreateIs403() throws Exception {
            create(body(uniqueEmail(), roleId("USER")))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
        }

        @Test
        @WithAnonymousUser
        void anonymousIs401() throws Exception {
            create(body(uniqueEmail(), roleId("USER")))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("AUTHENTICATION_REQUIRED"));
        }

        @Test
        @WithMockUser(authorities = "user:create")
        void withoutTheCsrfTokenIs403() throws Exception {
            mockMvc.perform(post("/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(uniqueEmail(), roleId("USER"))))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        }
    }
}
