package com.association.assofin.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.association.assofin.shared.security.refresh.RefreshTokenService;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.Cookie;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** AUTH-01 through the real endpoints: login, refresh, logout, with the real Redis. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class RefreshTokenFlowTest {

    private static final String ADMIN_EMAIL = "admin@test.local";
    private static final String ADMIN_PASSWORD = "test-admin-password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthCookieProperties accessCookie;

    @Autowired
    private RefreshTokenProperties refreshCookie;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private JwtService jwtService;

    @Test
    void loginSetsBothCookiesTheRefreshOneOnlyForTheAuthEndpoints() throws Exception {
        MockHttpServletResponse response = login();

        List<String> setCookies = response.getHeaders(HttpHeaders.SET_COOKIE);
        assertThat(setCookies).hasSize(2);
        assertThat(setCookies.get(1))
                .startsWith(refreshCookie.cookieName() + "=")
                .contains("Path=/api/v1/auth")
                // AUTH-02: the session's end is cut to whole seconds, so 7 days or one second less
                .containsPattern("Max-Age=(" + refreshCookie.absoluteTtl().toSeconds() + "|"
                        + (refreshCookie.absoluteTtl().toSeconds() - 1) + ");")
                .contains("HttpOnly")
                .contains("Secure")
                .contains("SameSite=Strict");
        assertThat(response.getContentAsString())
                .doesNotContain(response.getCookie(refreshCookie.cookieName()).getValue());
    }

    @Test
    void theLoginBodyHasAMessageAndNoTokenField() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\": \"%s\", \"password\": \"%s\"}".formatted(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void refreshIssuesANewPairAndTheNewAccessTokenWorks() throws Exception {
        MockHttpServletResponse login = login();
        Cookie oldRefresh = login.getCookie(refreshCookie.cookieName());

        MockHttpServletResponse refreshed = refresh(oldRefresh)
                .andExpect(status().isNoContent())
                .andReturn()
                .getResponse();

        Cookie newAccess = refreshed.getCookie(accessCookie.name());
        Cookie newRefresh = refreshed.getCookie(refreshCookie.cookieName());
        assertThat(newRefresh.getValue()).isNotBlank().isNotEqualTo(oldRefresh.getValue());
        mockMvc.perform(get("/roles").cookie(newAccess)).andExpect(status().isOk());
    }

    @Test
    void theLosingTabGets204WithoutTouchingTheWinnersCookies() throws Exception {
        Cookie oldRefresh = login().getCookie(refreshCookie.cookieName());
        Cookie winnersRefresh = refresh(oldRefresh)
                .andExpect(status().isNoContent())
                .andReturn()
                .getResponse()
                .getCookie(refreshCookie.cookieName());

        // Sent again at once: what a second tab does. The session is fine, so 204, but no Set-Cookie:
        // the browser keeps the cookies the first refresh just set.
        MockHttpServletResponse again = refresh(oldRefresh)
                .andExpect(status().isNoContent())
                .andReturn()
                .getResponse();

        assertThat(again.getHeaders(HttpHeaders.SET_COOKIE)).isEmpty();
        assertThat(again.getContentAsString()).isEmpty();
        // The losing request rotated nothing: the winner's token still renews the session.
        refresh(winnersRefresh).andExpect(status().isNoContent());
    }

    @Test
    void refreshWithoutACookieIsRefusedAndClearsBothCookies() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(post("/auth/refresh").with(csrf()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SESSION_EXPIRED"))
                .andReturn()
                .getResponse();

        assertThat(response.getHeaders(HttpHeaders.SET_COOKIE))
                .anyMatch(c -> c.startsWith(accessCookie.name() + "=;") && c.contains("Max-Age=0"))
                .anyMatch(c -> c.startsWith(refreshCookie.cookieName() + "=;")
                        && c.contains("Max-Age=0")
                        && c.contains("Path=/api/v1/auth"));
    }

    @Test
    void logoutRevokesTheSessionAndClearsBothCookies() throws Exception {
        Cookie refresh = login().getCookie(refreshCookie.cookieName());

        MockHttpServletResponse response = mockMvc.perform(
                        post("/auth/logout").with(csrf()).cookie(refresh))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse();

        assertThat(response.getHeaders(HttpHeaders.SET_COOKIE)).hasSize(2).allMatch(c -> c.contains("Max-Age=0"));
        refresh(refresh).andExpect(status().isUnauthorized());
    }

    @Test
    void aUserDisabledSinceTheLoginCannotRenewTheSession() throws Exception {
        String email = "auth01-" + UUID.randomUUID().toString().substring(0, 8) + "@example.org";
        jdbc.update(
                "insert into users (id, email, password, enabled, account_locked, role_id, version, created_at)"
                        + " values (nextval('users_seq'), ?, '{bcrypt}x', true, false,"
                        + " (select role_id from users where email = ?), 0, now())",
                email,
                ADMIN_EMAIL);
        long userId = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
        String token = refreshTokenService.issue(userId, email).token();

        jdbc.update("update users set enabled = false where email = ?", email);

        MockHttpServletResponse response = refresh(new Cookie(refreshCookie.cookieName(), token))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse();

        assertThat(response.getHeaders(HttpHeaders.SET_COOKIE)).hasSize(2).allMatch(c -> c.contains("Max-Age=0"));
        // Revoked, not only refused once: the user has no session left in Redis.
        assertThat(redis.hasKey("assofin:refresh:v2:user:" + userId)).isFalse();
        jdbc.update("delete from users where email = ?", email);
    }

    // ---- AUTH-02: the two kinds of token are never accepted for each other -----------------------

    @Test
    void anAccessTokenCannotRefresh() throws Exception {
        String accessJwt = login().getCookie(accessCookie.name()).getValue();

        refresh(new Cookie(refreshCookie.cookieName(), accessJwt)).andExpect(status().isUnauthorized());
    }

    @Test
    void aRefreshTokenCannotCallTheApi() throws Exception {
        String refreshJwt = login().getCookie(refreshCookie.cookieName()).getValue();

        mockMvc.perform(get("/roles").cookie(new Cookie(accessCookie.name(), refreshJwt)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshNeedsNoAccessCookieEvenAnExpiredOne() throws Exception {
        Cookie refresh = login().getCookie(refreshCookie.cookieName());
        Cookie garbageAccess = new Cookie(accessCookie.name(), "an.expired.or-broken-access-token");

        mockMvc.perform(post("/auth/refresh").with(csrf()).cookie(refresh, garbageAccess))
                .andExpect(status().isNoContent());
    }

    @Test
    void aForgedTokenNamingARealSessionLeavesThatSessionAlive() throws Exception {
        Cookie genuine = login().getCookie(refreshCookie.cookieName());
        RefreshTokenClaims real = jwtService.validateRefreshToken(genuine.getValue());
        // Same session, a much older version (which would be a reuse if genuine), the wrong key.
        String forged = Jwts.builder()
                .header()
                .type(JwtService.REFRESH_TOKEN_TYPE)
                .and()
                .id("forged")
                .issuer("assofin")
                .audience()
                .add("assofin-refresh")
                .and()
                .subject(real.email())
                .claim("sid", real.sessionId())
                .claim("version", 1)
                .expiration(Date.from(real.expiresAt()))
                .signWith(Jwts.SIG.HS256.key().build())
                .compact();

        refresh(new Cookie(refreshCookie.cookieName(), forged)).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/auth/logout").with(csrf()).cookie(new Cookie(refreshCookie.cookieName(), forged)))
                .andExpect(status().isOk());

        // Neither the forged refresh nor the forged logout ended the real session.
        refresh(genuine).andExpect(status().isNoContent());
    }

    private ResultActions refresh(Cookie cookie) throws Exception {
        return mockMvc.perform(post("/auth/refresh").with(csrf()).cookie(cookie));
    }

    private MockHttpServletResponse login() throws Exception {
        return mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "%s", "password": "%s"}
                                """.formatted(ADMIN_EMAIL, ADMIN_PASSWORD)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse();
    }
}
