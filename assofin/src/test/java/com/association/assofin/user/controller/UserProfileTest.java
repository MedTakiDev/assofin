package com.association.assofin.user.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.permission.PermissionRegistry;
import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import com.association.assofin.shared.security.permission.PermissionDefinition;
import com.association.assofin.user.entity.User;
import com.association.assofin.user.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

/**
 * BUG-05: GET /users/me, end to end (the test BUG-04 handed over): the bootstrap admin logs in, then
 * reads their profile. The JSON shape is compared strictly, so a new or leaked field fails the test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class UserProfileTest {

    private static final String ADMIN_EMAIL = "admin@test.local";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PermissionRegistry permissionRegistry;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthCookieProperties cookieProperties;

    /**
     * The access cookie, picked by its name: login also sets the refresh and XSRF-TOKEN cookies, in
     * no guaranteed order (taking the first one made this test depend on the test order).
     */
    private Cookie login() throws Exception {
        Cookie access = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "test-admin-password"}
                                """.formatted(ADMIN_EMAIL)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie(cookieProperties.name());
        if (access == null) {
            throw new AssertionError("login set no " + cookieProperties.name() + " cookie");
        }
        return access;
    }

    @Test
    void theProfileHasExactlyTheDocumentedShape() throws Exception {
        User admin = userRepository.findByEmail(ADMIN_EMAIL).orElseThrow();
        Map<String, Object> expected = new HashMap<>();
        expected.put("id", admin.getId());
        expected.put("firstname", admin.getFirstname());
        expected.put("lastname", admin.getLastname());
        expected.put("email", ADMIN_EMAIL);
        expected.put(
                "role",
                Map.of(
                        "name",
                        "ADMIN",
                        // every registered permission, sorted
                        "permissions",
                        permissionRegistry.all().stream()
                                .map(PermissionDefinition::value)
                                .sorted()
                                .toList()));

        mockMvc.perform(get("/users/me").cookie(login()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                // STRICT: no extra field (rolePermissions, version, createdAt...) and the permissions in order
                .andExpect(content().json(objectMapper.writeValueAsString(expected), JsonCompareMode.STRICT));
    }

    @Test
    void thePermissionsArePlainStrings() throws Exception {
        mockMvc.perform(get("/users/me").cookie(login()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role.permissions[0]").isString())
                .andExpect(jsonPath("$.role.rolePermissions").doesNotExist())
                .andExpect(jsonPath("$.role.id").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void anonymousCallersGet401() throws Exception {
        mockMvc.perform(get("/users/me")).andExpect(status().isUnauthorized());
    }
}
