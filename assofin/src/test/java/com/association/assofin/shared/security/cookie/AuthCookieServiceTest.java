package com.association.assofin.shared.security.cookie;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.shared.security.jwt.JwtProperties;
import com.association.assofin.shared.security.refresh.IssuedRefreshToken;
import com.association.assofin.shared.security.refresh.RefreshTokenProperties;
import jakarta.servlet.http.Cookie;
import java.io.IOException;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * Checks the cookie each profile really produces. The attributes are read from the real
 * {@code application.yml} with the profile file on top, exactly as Spring layers them, so removing or
 * changing a setting in those files fails here. Plain unit test: only the cookie settings are bound,
 * nothing else starts.
 */
class AuthCookieServiceTest {

    private static final long ONE_DAY_MS = 86_400_000L;
    private static final String JWT = "header.payload.signature";
    private static final String SHARED = "application.yml";
    private static final IssuedRefreshToken REFRESH = new IssuedRefreshToken(
            "header.refresh.signature", Duration.ofDays(6).plusHours(3));

    // ---------------------------------------------------------------------------------
    // Secure by default: an environment with no cookie configuration
    // ---------------------------------------------------------------------------------

    @Test
    void withoutConfigurationTheCookieIsSecure() throws IOException {
        ResponseCookie cookie = serviceFor(ONE_DAY_MS).createAccessTokenCookie(JWT);

        assertThat(cookie.getName()).isEqualTo("access_token");
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Strict");
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getDomain()).isNull();
    }

    @Test
    void aForgottenOrMisspelledProfileGetsTheProductionCookie() throws IOException {
        // Only application.yml applies: it must hold the production values, never the dev ones.
        ResponseCookie cookie = serviceFor(ONE_DAY_MS, SHARED).createAccessTokenCookie(JWT);

        assertThat(cookie.getName()).isEqualTo("__Host-access_token");
        assertThat(cookie.isSecure()).isTrue();
    }

    // ---------------------------------------------------------------------------------
    // Development profile
    // ---------------------------------------------------------------------------------

    @Test
    void devProfileUsesAPlainCookieForLocalHttp() throws IOException {
        ResponseCookie cookie =
                serviceFor(ONE_DAY_MS, SHARED, "application-dev.yml").createAccessTokenCookie(JWT);

        assertThat(cookie.getName()).isEqualTo("access_token");
        assertThat(cookie.isSecure()).isFalse();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Strict");
    }

    // ---------------------------------------------------------------------------------
    // Production profile
    // ---------------------------------------------------------------------------------

    @Test
    void prodProfileUsesASecureHostPrefixedCookie() throws IOException {
        ResponseCookie cookie =
                serviceFor(ONE_DAY_MS, SHARED, "application-prod.yml").createAccessTokenCookie(JWT);

        assertThat(cookie.getName()).isEqualTo("__Host-access_token");
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Strict");
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getDomain()).isNull();
    }

    // ---------------------------------------------------------------------------------
    // Lifetime follows the JWT
    // ---------------------------------------------------------------------------------

    @Test
    void cookieLifetimeIsTheJwtLifetime() throws IOException {
        ResponseCookie oneHour = serviceFor(3_600_000L).createAccessTokenCookie(JWT);
        ResponseCookie oneDay = serviceFor(ONE_DAY_MS).createAccessTokenCookie(JWT);

        assertThat(oneHour.getMaxAge()).isEqualTo(Duration.ofHours(1));
        assertThat(oneDay.getMaxAge()).isEqualTo(Duration.ofDays(1));
    }

    @Test
    void accessTokenCookieCarriesTheJwt() throws IOException {
        assertThat(serviceFor(ONE_DAY_MS).createAccessTokenCookie(JWT).getValue())
                .isEqualTo(JWT);
    }

    // ---------------------------------------------------------------------------------
    // Clearing cookie: must match the original, or the browser keeps it
    // ---------------------------------------------------------------------------------

    @Test
    void clearingCookieExpiresImmediatelyAndHasNoValue() throws IOException {
        ResponseCookie clearing = serviceFor(ONE_DAY_MS).createClearingCookie();

        assertThat(clearing.getMaxAge()).isEqualTo(Duration.ZERO);
        assertThat(clearing.getValue()).isEmpty();
    }

    @Test
    void clearingCookieMatchesTheAccessCookieInDev() throws IOException {
        assertClearingMatchesAccessCookie(serviceFor(ONE_DAY_MS, SHARED, "application-dev.yml"));
    }

    @Test
    void clearingCookieMatchesTheAccessCookieInProd() throws IOException {
        assertClearingMatchesAccessCookie(serviceFor(ONE_DAY_MS, SHARED, "application-prod.yml"));
    }

    @Test
    void clearingCookieMatchesAConfiguredDomainAndPath() {
        AuthCookieProperties properties = new AuthCookieProperties("x", true, "Lax", "/api", "example.com");

        assertClearingMatchesAccessCookie(
                new AuthCookieService(properties, jwtProperties(ONE_DAY_MS), refreshDefaults()));
    }

    private static void assertClearingMatchesAccessCookie(AuthCookieService service) {
        ResponseCookie access = service.createAccessTokenCookie(JWT);
        ResponseCookie clearing = service.createClearingCookie();

        assertThat(clearing.getName()).isEqualTo(access.getName());
        assertThat(clearing.getDomain()).isEqualTo(access.getDomain());
        assertThat(clearing.getPath()).isEqualTo(access.getPath());
        assertThat(clearing.isSecure()).isEqualTo(access.isSecure());
        assertThat(clearing.isHttpOnly()).isEqualTo(access.isHttpOnly());
        assertThat(clearing.getSameSite()).isEqualTo(access.getSameSite());
    }

    // ---------------------------------------------------------------------------------
    // Refresh cookie (AUTH-01)
    // ---------------------------------------------------------------------------------

    @Test
    void inProdTheRefreshCookieIsSecureAndOnlySentToTheAuthEndpoints() throws IOException {
        ResponseCookie cookie =
                serviceFor(ONE_DAY_MS, SHARED, "application-prod.yml").createRefreshTokenCookie(REFRESH);

        // __Secure- (not __Host-, which would force Path=/ and send it to every endpoint)
        assertThat(cookie.getName()).isEqualTo("__Secure-refresh_token");
        assertThat(cookie.getPath()).isEqualTo("/api/v1/auth");
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Strict");
        // AUTH-02: the time left in the session, given by the token, not a fixed 7 days
        assertThat(cookie.getMaxAge()).isEqualTo(REFRESH.maxAge());
    }

    @Test
    void devProfileUsesAPlainRefreshCookieForLocalHttp() throws IOException {
        ResponseCookie cookie =
                serviceFor(ONE_DAY_MS, SHARED, "application-dev.yml").createRefreshTokenCookie(REFRESH);

        assertThat(cookie.getName()).isEqualTo("refresh_token");
        assertThat(cookie.isSecure()).isFalse();
        assertThat(cookie.getPath()).isEqualTo("/api/v1/auth");
    }

    @Test
    void clearingRefreshCookieMatchesTheRefreshCookie() throws IOException {
        AuthCookieService service = serviceFor(ONE_DAY_MS, SHARED, "application-prod.yml");
        ResponseCookie refresh = service.createRefreshTokenCookie(REFRESH);
        ResponseCookie clearing = service.createClearingRefreshCookie();

        assertThat(clearing.getValue()).isEmpty();
        assertThat(clearing.getMaxAge()).isEqualTo(Duration.ZERO);
        assertThat(clearing.getName()).isEqualTo(refresh.getName());
        assertThat(clearing.getPath()).isEqualTo(refresh.getPath());
        assertThat(clearing.getDomain()).isEqualTo(refresh.getDomain());
        assertThat(clearing.isSecure()).isEqualTo(refresh.isSecure());
        assertThat(clearing.getSameSite()).isEqualTo(refresh.getSameSite());
    }

    @Test
    void extractsTheRefreshTokenFromItsOwnCookieOnly() throws IOException {
        AuthCookieService service = serviceFor(ONE_DAY_MS, SHARED, "application-prod.yml");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("__Host-access_token", JWT), new Cookie("__Secure-refresh_token", "opaque"));

        assertThat(service.extractRefreshToken(request)).isEqualTo("opaque");
        assertThat(service.extractAccessToken(request)).isEqualTo(JWT);
        assertThat(service.extractRefreshToken(new MockHttpServletRequest())).isNull();
    }

    // ---------------------------------------------------------------------------------
    // Reading the cookie back
    // ---------------------------------------------------------------------------------

    @Test
    void extractsTheTokenFromTheConfiguredCookie() throws IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("other", "x"), new Cookie("__Host-access_token", JWT));

        assertThat(serviceFor(ONE_DAY_MS, SHARED, "application-prod.yml").extractAccessToken(request))
                .isEqualTo(JWT);
    }

    @Test
    void ignoresACookieWithAnotherName() throws IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("token", JWT)); // the former cookie name

        assertThat(serviceFor(ONE_DAY_MS).extractAccessToken(request)).isNull();
    }

    @Test
    void returnsNullWhenTheRequestHasNoCookies() throws IOException {
        assertThat(serviceFor(ONE_DAY_MS).extractAccessToken(new MockHttpServletRequest()))
                .isNull();
    }

    // ---------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------

    /**
     * Builds the service from real configuration files, the same way Spring binds it at startup.
     * Later files win, like a profile file over application.yml. No file: only the record defaults.
     */
    private static AuthCookieService serviceFor(long jwtExpirationMs, String... files) throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        for (String file : files) {
            new YamlPropertySourceLoader()
                    .load(file, new ClassPathResource(file))
                    .forEach(environment.getPropertySources()::addFirst);
        }
        ConfigurationPropertySources.attach(environment);

        AuthCookieProperties properties =
                Binder.get(environment).bindOrCreate("application.security.cookie", AuthCookieProperties.class);

        RefreshTokenProperties refresh = Binder.get(environment)
                .bindOrCreate("application.security.refresh-token", RefreshTokenProperties.class);

        return new AuthCookieService(properties, jwtProperties(jwtExpirationMs), refresh);
    }

    private static RefreshTokenProperties refreshDefaults() {
        return new RefreshTokenProperties(
                "__Secure-refresh_token",
                "/api/v1/auth",
                Duration.ofHours(8),
                Duration.ofDays(7),
                Duration.ofSeconds(10));
    }

    private static JwtProperties jwtProperties(long expirationMs) {
        return new JwtProperties(
                "test-only-key",
                Duration.ofMillis(expirationMs),
                "assofin",
                "assofin-web",
                null,
                "test-only-refresh",
                null);
    }
}
