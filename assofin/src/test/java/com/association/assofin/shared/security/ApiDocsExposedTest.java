package com.association.assofin.shared.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** The API docs switched on, which is what the dev profile runs. Nothing else may become public. */
@SpringBootTest(properties = "application.security.expose-api-docs=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ApiDocsExposedTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthCookieProperties accessCookie;

    @Test
    void openApiDocumentIsPublic() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists());
    }

    /** ERR-01: the error format is part of the documented contract. */
    @Test
    void theErrorFormatIsDocumented() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.ProblemDetail.properties.code.enum")
                        .value(hasItems("ENTITY_NOT_FOUND", "VALIDATION_FAILED", "AUTHENTICATION_REQUIRED")))
                .andExpect(jsonPath("$.components.schemas.FieldViolation").exists())
                .andExpect(jsonPath("$.paths['/roles'].post.responses['4XX'].content['application/problem+json']")
                        .exists())
                .andExpect(jsonPath("$.paths['/roles'].post.responses['5XX']").exists())
                // BUG-09: the paging parameters are separate, optional query parameters
                .andExpect(jsonPath("$.paths['/roles'].get.parameters[*].name")
                        .value(containsInAnyOrder("page", "size", "sort", "direction")))
                .andExpect(jsonPath("$.paths['/roles'].get.parameters[?(@.required == true)]")
                        .isEmpty());
    }

    /** OPS-01: what the API is, which build, and how it is secured. */
    @Test
    void theDocumentNamesTheApiAndTheCookieThatSecuresIt() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Assofin API"))
                .andExpect(jsonPath("$.info.version").value("0.0.1-SNAPSHOT"))
                .andExpect(jsonPath("$.components.securitySchemes.accessTokenCookie.type")
                        .value("apiKey"))
                .andExpect(jsonPath("$.components.securitySchemes.accessTokenCookie.in")
                        .value("cookie"))
                .andExpect(jsonPath("$.components.securitySchemes.accessTokenCookie.name")
                        .value(accessCookie.name()))
                .andExpect(jsonPath("$.security[0].accessTokenCookie").exists())
                // The public endpoints need nothing; the others inherit the cookie requirement.
                .andExpect(jsonPath("$.paths['/auth/login'].post.security").isEmpty())
                .andExpect(jsonPath("$.paths['/auth/refresh'].post.security").isEmpty())
                .andExpect(jsonPath("$.paths['/roles'].get.security").doesNotExist());
    }

    /** SEC-07: Swagger UI sends the CSRF header itself, so "Try it out" works for POST, PATCH, DELETE. */
    @Test
    void swaggerUiSendsTheCsrfHeader() throws Exception {
        String initializer = mockMvc.perform(get("/swagger-ui/swagger-initializer.js"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        assertThat(initializer).contains("XSRF-TOKEN", "X-XSRF-TOKEN");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "/v3/api-docs/swagger-config",
                "/swagger-ui/index.html",
                "/swagger-ui/swagger-ui.css", // proves the UI loads its assets without /webjars/**
                "/swagger-ui/swagger-ui-bundle.js"
            })
    void swaggerUiAndItsAssetsArePublic(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/roles", "/users/me", "/ldap/anything", "/v2/api-docs", "/webjars/anything"})
    void everythingElseStaysProtected(String path) throws Exception {
        mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
    }
}
