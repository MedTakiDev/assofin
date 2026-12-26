package com.association.assofin.shared.security.csrf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import jakarta.servlet.http.Cookie;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * SEC-07: state-changing requests need the double-submit CSRF token. These tests never use
 * Spring's {@code csrf()} helper: they take the real cookie from a response and send it back the
 * way the Angular app does, cookie plus {@code X-XSRF-TOKEN} header.
 *
 * <p>A fresh application context: Spring Security's {@code csrf()} test helper, used by other test
 * classes, permanently swaps the CSRF repository of the context it runs in for a session-based test
 * one, after which no response carries the cookie. Production is not affected; this class checks
 * the real repository.
 */
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class CsrfProtectionTest {

    private static final String ROLE_JSON = "{\"name\": \"%s\", \"permissions\": []}";

    @Autowired
    private MockMvc mockMvc;

    /** The token cookie, as the first response of a visit sets it. */
    private Cookie tokenCookie() throws Exception {
        Cookie cookie =
                mockMvc.perform(get("/users/me")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertThat(cookie).as("XSRF-TOKEN cookie on the first response").isNotNull();
        return cookie;
    }

    @Test
    void everyResponseGivesTheAppATokenItCanRead() throws Exception {
        List<String> setCookies =
                mockMvc.perform(get("/users/me")).andReturn().getResponse().getHeaders(HttpHeaders.SET_COOKIE);

        assertThat(setCookies)
                .anySatisfy(cookie -> assertThat(cookie)
                        .startsWith("XSRF-TOKEN=")
                        .contains("Path=/;", "Secure")
                        .doesNotContain("HttpOnly", "Path=/api"));
    }

    @Test
    @WithMockUser(authorities = "role:create")
    void aStateChangingRequestWithoutTheHeaderIsRefused() throws Exception {
        Cookie token = tokenCookie();

        // What a forged request looks like: the browser adds the cookie, nobody can add the header.
        mockMvc.perform(json(post("/roles"), "CSRF_FORGED").cookie(token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }

    @Test
    @WithMockUser(authorities = "role:create")
    void aHeaderThatDoesNotMatchTheCookieIsRefused() throws Exception {
        mockMvc.perform(json(post("/roles"), "CSRF_WRONG").cookie(tokenCookie()).header("X-XSRF-TOKEN", "guessed"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }

    @Test
    @WithMockUser(authorities = "role:create")
    void theCookieCopiedIntoTheHeaderIsAccepted() throws Exception {
        Cookie token = tokenCookie();

        mockMvc.perform(json(post("/roles"), "CSRF_OK").cookie(token).header("X-XSRF-TOKEN", token.getValue()))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(authorities = {"role:update", "role:delete"})
    void patchAndDeleteAreProtectedToo() throws Exception {
        mockMvc.perform(json(patch("/roles/999999999"), "CSRF_PATCH").cookie(tokenCookie()))
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
        mockMvc.perform(delete("/roles/999999999").cookie(tokenCookie()))
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }

    /** Login is the only exception: there is no session yet to protect. */
    @Test
    void loginNeedsNoToken() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"admin@test.local\", \"password\": \"test-admin-password\"}"))
                .andExpect(status().isOk());
    }

    /** Refresh and logout act on the session, so they need the token like any other call. */
    @ParameterizedTest
    @ValueSource(strings = {"/auth/refresh", "/auth/logout"})
    void refreshAndLogoutNeedTheToken(String path) throws Exception {
        mockMvc.perform(post(path).cookie(tokenCookie()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_TOKEN_INVALID"));
    }

    /** Reading never needs a token: GET changes nothing. */
    @Test
    @WithMockUser(authorities = "role:read")
    void readsNeedNoToken() throws Exception {
        mockMvc.perform(get("/roles")).andExpect(status().isOk());
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String roleName) {
        return request.contentType(MediaType.APPLICATION_JSON).content(ROLE_JSON.formatted(roleName));
    }
}
