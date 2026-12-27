package com.association.assofin.role.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.role.SystemRole;
import com.association.assofin.role.repository.RoleRepository;
import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * BUG-10: create validation, PATCH semantics, DELETE, and the protection of the system roles. Every
 * test uses its own role name, because the database is shared with the other test classes.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@WithMockUser(authorities = {"role:read", "role:create", "role:update", "role:delete"})
class RoleManagementTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JdbcTemplate jdbc;

    private static String uniqueName() {
        return "T_"
                + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private ResultActions create(String json) throws Exception {
        return mockMvc.perform(post("/roles")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions patchRole(long id, String json) throws Exception {
        return mockMvc.perform(patch("/roles/{id}", id)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private long createRole(String name, String permissionsJson) throws Exception {
        String body = create("{\"name\": \"%s\", \"permissions\": %s}".formatted(name, permissionsJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.system").value(false))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long idOf(SystemRole role) {
        return roleRepository.findByName(role.name()).orElseThrow().getId();
    }

    @Nested
    class Create {

        @ParameterizedTest(name = "name \"{0}\" is refused")
        @ValueSource(strings = {"", " ", "editor", "Editor", "1EDITOR", "MY ROLE", "ROLE_EDITOR", "EDITOR-X"})
        void aNameOutsideTheRulesIs400(String name) throws Exception {
            create("{\"name\": \"%s\", \"permissions\": []}".formatted(name))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.errors[0].field").value("name"));
        }

        @Test
        void aNameOver50CharactersIs400() throws Exception {
            create("{\"name\": \"%s\", \"permissions\": []}".formatted("A".repeat(51)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("name"));
        }

        @Test
        void permissionsAreRequiredButMayBeEmpty() throws Exception {
            create("{\"name\": \"%s\"}".formatted(uniqueName()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("permissions"));

            createRole(uniqueName(), "[]");
        }

        @Test
        void aBlankPermissionNameIs400() throws Exception {
            create("{\"name\": \"%s\", \"permissions\": [\" \"]}".formatted(uniqueName()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        }
    }

    @Nested
    class Patch {

        @Test
        void onlyTheNameChangesWhenOnlyTheNameIsSent() throws Exception {
            long id = createRole(uniqueName(), "[\"role:read\"]");
            String renamed = uniqueName();

            patchRole(id, "{\"name\": \"%s\"}".formatted(renamed))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value(renamed))
                    .andExpect(jsonPath("$.permissions").value(containsInAnyOrder("role:read")));
        }

        @Test
        void onlyThePermissionsChangeWhenOnlyThePermissionsAreSent() throws Exception {
            String name = uniqueName();
            long id = createRole(name, "[\"role:read\"]");

            patchRole(id, "{\"permissions\": [\"user:read\", \"user:update\"]}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value(name))
                    .andExpect(jsonPath("$.permissions").value(containsInAnyOrder("user:read", "user:update")));
        }

        @Test
        void anEmptyBodyChangesNothing() throws Exception {
            String name = uniqueName();
            long id = createRole(name, "[\"role:read\"]");

            patchRole(id, "{}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value(name))
                    .andExpect(jsonPath("$.permissions").value(containsInAnyOrder("role:read")));
        }

        @ParameterizedTest(name = "name \"{0}\" is refused")
        @ValueSource(strings = {"", "lower", "ROLE_X"})
        void aPresentNameIsValidated(String name) throws Exception {
            long id = createRole(uniqueName(), "[]");

            patchRole(id, "{\"name\": \"%s\"}".formatted(name))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("name"));
        }

        @Test
        void anUnknownRoleIs404() throws Exception {
            patchRole(999_999, "{}")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ENTITY_NOT_FOUND"));
        }

        @Test
        void renamingToAnExistingNameIs409() throws Exception {
            long id = createRole(uniqueName(), "[]");

            patchRole(id, "{\"name\": \"USER\"}")
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("ENTITY_ALREADY_EXISTS"));
        }
    }

    @Nested
    class Delete {

        @Test
        void aRoleNobodyHoldsIsDeleted() throws Exception {
            long id = createRole(uniqueName(), "[\"role:read\"]"); // its grant goes with it

            mockMvc.perform(delete("/roles/{id}", id).with(csrf())).andExpect(status().isNoContent());

            assertThat(roleRepository.findById(id)).isEmpty();
            mockMvc.perform(delete("/roles/{id}", id).with(csrf())).andExpect(status().isNotFound());
        }

        @Test
        void aRoleStillAssignedToAUserIs409() throws Exception {
            String name = uniqueName();
            long id = createRole(name, "[]");
            jdbc.update(
                    "insert into users (id, email, password, enabled, account_locked, role_id, version, created_at)"
                            + " values (nextval('users_seq'), ?, 'x', true, false, ?, 0, now())",
                    name.toLowerCase() + "@example.org",
                    id);

            mockMvc.perform(delete("/roles/{id}", id).with(csrf()))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("RESOURCE_IN_USE"))
                    .andExpect(jsonPath("$.detail")
                            .value("Role " + name + " is still assigned to 1 user(s); reassign them first"));
            assertThat(roleRepository.findById(id)).isPresent();
        }

        @Test
        @WithMockUser(authorities = "role:update")
        void withoutRoleDeleteIs403() throws Exception {
            mockMvc.perform(delete("/roles/{id}", 999_999).with(csrf())).andExpect(status().isForbidden());
        }
    }

    /** The priority of BUG-10: a renamed ADMIN stopped the application at the next start. */
    @Nested
    class SystemRoles {

        @ParameterizedTest(name = "{0} cannot be renamed")
        @ValueSource(strings = {"ADMIN", "USER"})
        void cannotBeRenamed(String role) throws Exception {
            patchRole(idOf(SystemRole.valueOf(role)), "{\"name\": \"HACKED\"}")
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("PROTECTED_RESOURCE"))
                    .andExpect(jsonPath("$.detail").value("System role " + role + " cannot be renamed"));
        }

        @ParameterizedTest(name = "{0} cannot be deleted")
        @ValueSource(strings = {"ADMIN", "USER"})
        void cannotBeDeleted(String role) throws Exception {
            mockMvc.perform(delete("/roles/{id}", idOf(SystemRole.valueOf(role)))
                            .with(csrf()))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("PROTECTED_RESOURCE"));
        }

        @Test
        void adminCannotLoseItsPermissions() throws Exception {
            patchRole(idOf(SystemRole.ADMIN), "{\"permissions\": []}")
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("PROTECTED_RESOURCE"))
                    .andExpect(jsonPath("$.detail").value("The permissions of the ADMIN role cannot be changed"));
        }

        @Test
        void sendingTheCurrentValuesBackIsAllowed() throws Exception {
            // A form usually sends the whole role back: unchanged values are not a rename or a change.
            patchRole(idOf(SystemRole.ADMIN), "{\"name\": \"ADMIN\", \"permissions\": %s}".formatted(allPermissions()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.system").value(true));
        }

        @Test
        void userPermissionsStayEditable() throws Exception {
            long user = idOf(SystemRole.USER);
            try {
                patchRole(user, "{\"permissions\": [\"role:read\"]}")
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.permissions").value(containsInAnyOrder("role:read")));
            } finally {
                // BootstrapInitializersTest expects USER without permissions
                patchRole(user, "{\"permissions\": []}")
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.permissions").value(empty()));
            }
        }

        private String allPermissions() {
            return jdbc.queryForList("select name from permission order by name", String.class).stream()
                    .map(name -> "\"" + name + "\"")
                    .toList()
                    .toString();
        }
    }
}
