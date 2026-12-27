package com.association.assofin.journey;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.HttpCookie;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * TST-01: the whole session, through the real server and a client that keeps cookies the way a
 * browser does. The other flow tests use MockMvc, which has no context path ({@code /api/v1}) and
 * hands every cookie back by hand; here the cookie jar alone decides what is sent where, so a wrong
 * {@code Path} or name would break the journey.
 *
 * <p>Plain HTTP, so the cookies are those of local development ({@code application-dev.yml}): a
 * browser never sends a {@code Secure} or {@code __Host-} cookie without TLS, and neither does this
 * client.
 *
 * <p>Every POST carries the CSRF header the way the Angular app does (SEC-07), and one forged POST
 * without it is refused.
 *
 * <p>The second journey is step 1.6's: the administrator creates a member, who signs in with the
 * password the administrator chose and is refused what only administrators may do.
 */
@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {
            "application.security.cookie.name=access_token",
            "application.security.cookie.secure=false",
            "application.security.refresh-token.cookie-name=refresh_token"
        })
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class UserJourneyTest {

    private static final String ADMIN_EMAIL = "admin@test.local";
    private static final String ADMIN_PASSWORD = "test-admin-password";

    @Value("${local.server.port}")
    private int port;

    private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
    private final HttpClient browser =
            HttpClient.newBuilder().cookieHandler(cookies).build();

    @Test
    void theAdministratorSignsInWorksRenewsTheSessionAndSignsOut() throws Exception {
        // Before signing in, nothing is reachable. That first response already brings the CSRF cookie.
        HttpResponse<String> anonymous = get("/users/me");
        assertThat(anonymous.statusCode()).isEqualTo(401);

        // 1. Sign in: two cookies, no token in the body.
        HttpResponse<String> login =
                post("/auth/login", "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(ADMIN_EMAIL, ADMIN_PASSWORD));
        assertThat(login.statusCode()).isEqualTo(200);
        assertThat(login.body()).doesNotContain("eyJ"); // no JWT in JSON
        assertThat(cookie("access_token").getPath()).isEqualTo("/");
        assertThat(cookie("refresh_token").getPath()).isEqualTo("/api/v1/auth");
        assertThat(cookie("access_token").isHttpOnly()).isTrue();
        assertThat(cookie("refresh_token").isHttpOnly()).isTrue();

        // The refresh cookie only travels to the auth endpoints, never to the rest of the API.
        assertThat(cookieHeaderFor("/api/v1/users/me"))
                .contains("access_token=")
                .doesNotContain("refresh_token=");
        assertThat(cookieHeaderFor("/api/v1/auth/refresh")).contains("refresh_token=");

        // 2. Work: read the profile, then use a permission (ADMIN holds every one).
        HttpResponse<String> me = get("/users/me");
        assertThat(me.statusCode()).isEqualTo(200);
        assertThat(me.body()).contains("\"email\":\"" + ADMIN_EMAIL + "\"", "\"role:create\"");

        // SEC-07: the CSRF cookie came with the first responses, readable by the app (not HttpOnly),
        // for the whole site (Path=/) so pages like /auth can read it.
        assertThat(cookie("XSRF-TOKEN").isHttpOnly()).isFalse();
        assertThat(cookie("XSRF-TOKEN").getPath()).isEqualTo("/");
        assertThat(anonymous.headers().allValues("set-cookie"))
                .filteredOn(header -> header.startsWith("XSRF-TOKEN="))
                .singleElement()
                .asString()
                .contains("SameSite=Strict");

        // A forged request: the browser sends the cookies, but another site can't read the token to
        // put it in the header.
        HttpResponse<String> forged = browser.send(
                request("/roles")
                        .header("Content-Type", "application/json")
                        .POST(BodyPublishers.ofString("{\"name\":\"FORGED\",\"permissions\":[]}"))
                        .build(),
                BodyHandlers.ofString());
        assertThat(forged.statusCode()).isEqualTo(403);
        assertThat(forged.body()).contains("\"code\":\"CSRF_TOKEN_INVALID\"");

        HttpResponse<String> created = post("/roles", "{\"name\":\"TREASURER\",\"permissions\":[\"role:read\"]}");
        assertThat(created.statusCode()).isEqualTo(201);
        assertThat(get("/roles").body()).contains("\"TREASURER\"");

        // 3. Renew (204, no body): both cookies are replaced, and the new access token works.
        String accessBefore = cookie("access_token").getValue();
        String refreshBefore = cookie("refresh_token").getValue();
        HttpResponse<String> refresh = post("/auth/refresh", "");
        assertThat(refresh.statusCode()).isEqualTo(204);
        assertThat(cookie("access_token").getValue()).isNotEqualTo(accessBefore);
        assertThat(cookie("refresh_token").getValue()).isNotEqualTo(refreshBefore);
        assertThat(get("/users/me").statusCode()).isEqualTo(200);

        // 4. Sign out: the cookies are gone, and the session can't be renewed any more.
        String refreshAtLogout = cookie("refresh_token").getValue();
        assertThat(post("/auth/logout", "").statusCode()).isEqualTo(200);
        assertThat(cookies.getCookieStore().getCookies())
                .extracting(HttpCookie::getName)
                .doesNotContain("access_token", "refresh_token");
        assertThat(get("/users/me").statusCode()).isEqualTo(401);

        // Even if the old refresh cookie had been copied before sign-out, it is revoked on the server.
        HttpResponse<String> replay = browser.send(
                request("/auth/refresh")
                        .header("Cookie", "refresh_token=" + refreshAtLogout)
                        .header("X-XSRF-TOKEN", cookie("XSRF-TOKEN").getValue())
                        .POST(BodyPublishers.noBody())
                        .build(),
                BodyHandlers.ofString());
        assertThat(replay.statusCode()).isEqualTo(401);
    }

    @Test
    void theAdministratorCreatesAMemberWhoSignsInAndIsRefusedAdministration() throws Exception {
        String email = "member-" + UUID.randomUUID() + "@test.local";
        String password = "Member-Password-2026";
        get("/users/me"); // the CSRF cookie
        assertThat(post("/auth/login", credentials(ADMIN_EMAIL, ADMIN_PASSWORD)).statusCode())
                .isEqualTo(200);

        // 1. The administrator finds the USER role and creates the account with it.
        HttpResponse<String> roles = get("/roles?sort=id&size=100");
        assertThat(roles.statusCode()).isEqualTo(200);
        List<Number> userRole = JsonPath.read(roles.body(), "$.content[?(@.name == 'USER')].id");
        String body = """
                {"firstname": "Mia", "lastname": "Member", "email": "%s", "password": "%s",
                 "roleId": %d, "enabled": true}""".formatted(
                email.toUpperCase(Locale.ROOT), password, userRole.getFirst().longValue());
        HttpResponse<String> created = post("/users", body);
        assertThat(created.statusCode()).isEqualTo(201);
        assertThat((String) JsonPath.read(created.body(), "$.email")).isEqualTo(email); // normalized
        assertThat(created.body()).doesNotContain(password).doesNotContain("\"password\"");
        assertThat(post("/auth/logout", "").statusCode()).isEqualTo(200);

        // 2. The member signs in, whatever the case of the email, and sees their own profile.
        assertThat(post("/auth/login", credentials(" " + email.toUpperCase(Locale.ROOT), password))
                        .statusCode())
                .isEqualTo(200);
        HttpResponse<String> me = get("/users/me");
        assertThat(me.statusCode()).isEqualTo(200);
        assertThat((String) JsonPath.read(me.body(), "$.role.name")).isEqualTo("USER");

        // 3. USER holds no permission: no account creation (403, not the 409 the taken email would
        // give: the permission is checked first), no roles.
        assertThat(post("/users", body).statusCode()).isEqualTo(403);
        assertThat(get("/roles").statusCode()).isEqualTo(403);
    }

    private static String credentials(String email, String password) {
        return "{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password);
    }

    private HttpCookie cookie(String name) {
        return cookies.getCookieStore().getCookies().stream()
                .filter(c -> c.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no cookie " + name));
    }

    /** What the cookie jar would send with a request to this path. */
    private String cookieHeaderFor(String path) throws IOException {
        List<String> header =
                cookies.get(URI.create(base() + path), java.util.Map.of()).getOrDefault("Cookie", List.of());
        return String.join("; ", header);
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return browser.send(request(path).GET().build(), BodyHandlers.ofString());
    }

    /**
     * A POST as the Angular app sends it: with the CSRF token copied from the XSRF-TOKEN cookie into
     * the X-XSRF-TOKEN header, once the cookie exists (SEC-07; the first call, login, is exempt).
     */
    private HttpResponse<String> post(String path, String json) throws IOException, InterruptedException {
        HttpRequest.Builder builder =
                request(path).header("Content-Type", "application/json").POST(BodyPublishers.ofString(json));
        cookies.getCookieStore().getCookies().stream()
                .filter(c -> c.getName().equals("XSRF-TOKEN"))
                .findFirst()
                .ifPresent(token -> builder.header("X-XSRF-TOKEN", token.getValue()));
        return browser.send(builder.build(), BodyHandlers.ofString());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(base() + "/api/v1" + path));
    }

    private String base() {
        return "http://localhost:" + port;
    }
}
