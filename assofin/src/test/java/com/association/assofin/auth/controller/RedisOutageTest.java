package com.association.assofin.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import com.association.assofin.shared.security.jwt.JwtService;
import com.association.assofin.shared.security.jwt.RefreshTokenClaims;
import com.association.assofin.shared.security.refresh.RefreshTokenProperties;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.net.ServerSocket;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * AUTH-01 with Redis down: the access token is checked without Redis, so signed-in users keep working;
 * only renewing a session fails, with a 503. Its own context: PostgreSQL only, Redis pointed at a port
 * where nothing listens.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(RedisOutageTest.PostgresOnly.class)
class RedisOutageTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class PostgresOnly {
        @Bean
        @ServiceConnection
        PostgreSQLContainer postgresContainer() {
            return new PostgreSQLContainer(DockerImageName.parse(TestcontainersConfiguration.POSTGRES_IMAGE));
        }
    }

    @DynamicPropertySource
    static void redisNowhere(DynamicPropertyRegistry registry) throws IOException {
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort(); // free, and nothing listens once the socket is closed
        }
        registry.add("spring.data.redis.host", () -> "127.0.0.1");
        registry.add("spring.data.redis.port", () -> closedPort);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthCookieProperties accessCookie;

    @Autowired
    private RefreshTokenProperties refreshCookie;

    @Test
    void aValidAccessTokenStillWorks() throws Exception {
        String jwt = jwtService.generateToken(userDetailsService.loadUserByUsername("admin@test.local"));

        mockMvc.perform(get("/roles").cookie(new Cookie(accessCookie.name(), jwt)))
                .andExpect(status().isOk());
    }

    @Test
    void refreshAnswers503WithoutInternalDetails() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(post("/auth/refresh")
                        .with(csrf())
                        .cookie(new Cookie(refreshCookie.cookieName(), genuineRefreshToken())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("SESSION_STORE_UNAVAILABLE"))
                .andExpect(jsonPath("$.errorId").isNotEmpty())
                .andReturn()
                .getResponse();

        assertThat(response.getContentAsString())
                .doesNotContainIgnoringCase("redis")
                .doesNotContain("127.0.0.1");
        // A 503 is not the end of the session: the cookies stay, the client can retry later.
        assertThat(response.getHeaders(HttpHeaders.SET_COOKIE)).isEmpty();
    }

    @Test
    void loginStillWorksWithAnAccessTokenOnly() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "admin@test.local", "password": "test-admin-password"}
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse();

        assertThat(response.getCookie(accessCookie.name()).getValue()).isNotBlank();
        assertThat(response.getCookie(refreshCookie.cookieName()).getMaxAge()).isZero();
    }

    @Test
    void logoutClearsTheCookiesButAnswers503BecauseTheRevocationIsUnconfirmed() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(post("/auth/logout")
                        .with(csrf())
                        .cookie(new Cookie(refreshCookie.cookieName(), genuineRefreshToken())))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("SESSION_REVOCATION_UNAVAILABLE"))
                .andExpect(jsonPath("$.errorId").isNotEmpty())
                .andExpect(jsonPath("$.detail").value(containsString("signed out")))
                .andReturn()
                .getResponse();

        // The error response keeps the clearing cookies set before the failure.
        assertThat(response.getHeaders(HttpHeaders.SET_COOKIE)).hasSize(2).allMatch(c -> c.contains("Max-Age=0"));
        assertThat(response.getContentAsString())
                .doesNotContainIgnoringCase("redis")
                .doesNotContain("renew");
    }

    @Test
    void logoutWithAnInvalidRefreshTokenTrustsNothingAndSucceeds() throws Exception {
        // AUTH-02: an invalid token names no session that could be revoked, so Redis isn't asked.
        mockMvc.perform(post("/auth/logout").with(csrf()).cookie(new Cookie(refreshCookie.cookieName(), "not-a-jwt")))
                .andExpect(status().isOk());
    }

    /**
     * Validly signed, so the request gets past verification and the user check and reaches Redis: only
     * then does the outage show. An invalid token would be refused before (401).
     */
    private String genuineRefreshToken() {
        return jwtService.generateRefreshToken(new RefreshTokenClaims(
                "admin@test.local",
                "outage-session",
                1,
                "outage-token",
                Instant.now().plus(Duration.ofDays(1)).truncatedTo(ChronoUnit.SECONDS)));
    }

    @Test
    void logoutWithoutARefreshCookieHasNothingToRevokeAndSucceeds() throws Exception {
        // An access-only session (opened while Redis was down) has no server-side session to end.
        MockHttpServletResponse response = mockMvc.perform(post("/auth/logout").with(csrf()))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse();

        assertThat(response.getHeaders(HttpHeaders.SET_COOKIE)).hasSize(2).allMatch(c -> c.contains("Max-Age=0"));
    }
}
