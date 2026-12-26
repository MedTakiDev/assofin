package com.association.assofin.role.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.shared.error.BusinessErrorCodes;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** The role endpoints' business failures reach the client as 4xx with their catalog code (BUG-11). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@WithMockUser(authorities = {"role:create", "role:update"})
class RoleErrorsTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void creatingARoleWithAnExistingNameReturns409() throws Exception {
        mockMvc.perform(post("/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "ADMIN", "permissions": []}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENTITY_ALREADY_EXISTS.name()))
                .andExpect(jsonPath("$.detail").value("Role with name ADMIN already exists"));
    }

    @Test
    void updatingAMissingRoleReturns404() throws Exception {
        mockMvc.perform(patch("/roles/999999999")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "ANY", "permissions": []}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENTITY_NOT_FOUND.name()))
                .andExpect(jsonPath("$.detail").value("Role with id 999999999 not found"));
    }

    @Test
    void grantingAnUnknownPermissionReturns404() throws Exception {
        mockMvc.perform(post("/roles")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "BUG11_TEST", "permissions": ["no:such"]}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENTITY_NOT_FOUND.name()));
    }
}
