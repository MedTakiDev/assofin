package com.association.assofin.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.auth.service.AuthenticationService;
import com.association.assofin.shared.error.TooManyAttemptsException;
import com.association.assofin.shared.logging.audit.AuditLogger;
import com.association.assofin.shared.security.jwt.JwtService;
import com.association.assofin.shared.security.refresh.RefreshTokenService;
import com.association.assofin.shared.security.throttle.AuthThrottle;
import com.association.assofin.shared.security.throttle.AuthThrottleProperties;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * SEC-06 through the real endpoints and a real Redis, with low limits: 3 failures per email, 5 per
 * address, 8 requests per address. Each test uses its own addresses (TEST-NET ranges), and the
 * throttle keys are removed around each test, so the tests don't depend on each other.
 */
@SpringBootTest(
        properties = {
            "application.security.auth-throttle.max-failures-per-email=3",
            "application.security.auth-throttle.max-failures-per-address=5",
            "application.security.auth-throttle.failure-window=15m",
            "application.security.auth-throttle.max-requests-per-address=8",
            "application.security.auth-throttle.request-window=1m"
        })
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class AuthThrottleTest {

    private static final String ADMIN_EMAIL = "admin@test.local";
    private static final String ADMIN_PASSWORD = "test-admin-password";
    private static final String KEYS = "assofin:throttle:v1:*";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private AuthThrottle authThrottle;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private UserDetailsService userDetailsService;

    @BeforeEach
    @AfterEach
    void clearThrottleKeys() {
        Set<String> keys = redis.keys(KEYS);
        if (!keys.isEmpty()) {
            redis.delete(keys);
        }
    }

    @Test
    void afterTheEmailLimitEvenTheRightPasswordGets429BeforeAnyCheck() throws Exception {
        for (int i = 0; i < 3; i++) {
            login(ADMIN_EMAIL, "wrong", "192.0.2.10").andExpect(status().isUnauthorized());
        }

        login(ADMIN_EMAIL, ADMIN_PASSWORD, "192.0.2.11")
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("TOO_MANY_ATTEMPTS"))
                // No session cookie (the CSRF cookie, set on every response, is not one: SEC-07)
                .andExpect(result -> assertThat(result.getResponse().getHeaders(HttpHeaders.SET_COOKIE))
                        .noneMatch(cookie -> cookie.contains("access_token") || cookie.contains("refresh_token")))
                .andExpect(
                        result -> assertThat(Long.parseLong(result.getResponse().getHeader(HttpHeaders.RETRY_AFTER)))
                                .isBetween(1L, 900L));
    }

    @Test
    void anUnknownEmailIsCountedAndAnsweredExactlyLikeAnExistingOne() throws Exception {
        String unknown = "nobody-" + UUID.randomUUID() + "@test.local";
        String wrongPassword = login(ADMIN_EMAIL, "wrong", "192.0.2.20")
                .andReturn()
                .getResponse()
                .getContentAsString();
        String unknownEmail =
                login(unknown, "wrong", "192.0.2.21").andReturn().getResponse().getContentAsString();
        assertThat(withoutTimestamp(unknownEmail)).isEqualTo(withoutTimestamp(wrongPassword));

        login(unknown, "wrong", "192.0.2.21").andExpect(status().isUnauthorized());
        login(unknown, "wrong", "192.0.2.21").andExpect(status().isUnauthorized());
        login(unknown, "wrong", "192.0.2.22")
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("TOO_MANY_ATTEMPTS"));
    }

    @Test
    void theCaseOfTheEmailDoesNotGiveExtraAttempts() throws Exception {
        login("Nobody@Test.Local", "wrong", "192.0.2.30").andExpect(status().isUnauthorized());
        login("nobody@test.local", "wrong", "192.0.2.31").andExpect(status().isUnauthorized());
        login(" NOBODY@TEST.LOCAL ", "wrong", "192.0.2.32").andExpect(status().isUnauthorized());

        login("nobody@test.local", "wrong", "192.0.2.33").andExpect(status().isTooManyRequests());
    }

    @Test
    void aSuccessfulLoginClearsTheEmailsFailures() throws Exception {
        login(ADMIN_EMAIL, "wrong", "192.0.2.40").andExpect(status().isUnauthorized());
        login(ADMIN_EMAIL, "wrong", "192.0.2.40").andExpect(status().isUnauthorized());
        login(ADMIN_EMAIL, ADMIN_PASSWORD, "192.0.2.40").andExpect(status().isOk());

        // Three more failures are allowed again: without the reset, the third would be refused.
        for (int i = 0; i < 3; i++) {
            login(ADMIN_EMAIL, "wrong", "192.0.2.41").andExpect(status().isUnauthorized());
        }
        login(ADMIN_EMAIL, "wrong", "192.0.2.41").andExpect(status().isTooManyRequests());
    }

    @Test
    void oneAddressGuessingManyEmailsIsStoppedAndOtherAddressesAreNot() throws Exception {
        String guesser = "198.51.100.7";
        for (int i = 0; i < 5; i++) {
            login("victim-" + i + "@test.local", "wrong", guesser).andExpect(status().isUnauthorized());
        }

        login("victim-99@test.local", "wrong", guesser).andExpect(status().isTooManyRequests());
        login(ADMIN_EMAIL, ADMIN_PASSWORD, "198.51.100.8").andExpect(status().isOk());
    }

    @Test
    void aValidLoginDoesNotResetTheFailuresOfItsAddress() throws Exception {
        String address = "198.51.100.20";
        for (int i = 0; i < 4; i++) {
            login("victim-" + i + "@test.local", "wrong", address).andExpect(status().isUnauthorized());
        }
        login(ADMIN_EMAIL, ADMIN_PASSWORD, address).andExpect(status().isOk());

        login("victim-4@test.local", "wrong", address).andExpect(status().isUnauthorized());
        login("victim-5@test.local", "wrong", address).andExpect(status().isTooManyRequests());
    }

    @Test
    void refreshAndLoginShareTheRequestLimitAndA429KeepsTheCookies() throws Exception {
        String address = "203.0.113.5";
        login(ADMIN_EMAIL, ADMIN_PASSWORD, address).andExpect(status().isOk());
        for (int i = 0; i < 7; i++) {
            refresh(address).andExpect(status().isUnauthorized());
        }

        refresh(address)
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("TOO_MANY_ATTEMPTS"))
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                // Not a session failure: the client keeps its cookies and waits.
                .andExpect(header().doesNotExist(HttpHeaders.SET_COOKIE));
        login(ADMIN_EMAIL, ADMIN_PASSWORD, address).andExpect(status().isTooManyRequests());
        refresh("203.0.113.6").andExpect(status().isUnauthorized());
    }

    @Test
    void parallelGuessesCanNotExceedTheEmailLimit() throws Exception {
        AuthenticationService service = service(request -> {
            throw new BadCredentialsException("Bad credentials");
        });
        int threads = 12;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> outcomes = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                String address = "203.0.113." + (100 + i);
                outcomes.add(pool.submit((Callable<String>) () -> {
                    start.await();
                    try {
                        service.authenticate(new AuthenticationRequestDTO("target@test.local", "guess"), address);
                        return "accepted";
                    } catch (BadCredentialsException e) {
                        return "checked";
                    } catch (TooManyAttemptsException e) {
                        return "refused";
                    }
                }));
            }
            start.countDown();
            List<String> results = new ArrayList<>();
            for (Future<String> outcome : outcomes) {
                results.add(outcome.get());
            }
            assertThat(results).filteredOn("checked"::equals).hasSize(3);
            assertThat(results).filteredOn("refused"::equals).hasSize(threads - 3);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void aServerFailureDuringLoginIsNotCountedAsAGuess() {
        AuthenticationService databaseDown = service(request -> {
            throw new InternalAuthenticationServiceException("connection refused");
        });
        for (int i = 0; i < 6; i++) {
            assertThatThrownBy(() -> databaseDown.authenticate(
                            new AuthenticationRequestDTO("member@test.local", "right"), "203.0.113.50"))
                    .isInstanceOf(InternalAuthenticationServiceException.class);
        }
    }

    @Test
    void neitherTheEmailNorTheAddressIsStoredInClear() throws Exception {
        login("visible-" + UUID.randomUUID() + "@test.local", "wrong", "192.0.2.77");

        Set<String> keys = redis.keys(KEYS);
        assertThat(keys).isNotEmpty();
        assertThat(keys).noneMatch(key -> key.contains("@") || key.contains("192.0.2.77"));
        assertThat(keys).allSatisfy(key -> assertThat(redis.getExpire(key)).isPositive());
    }

    @Test
    void theLimitsAreCheckedAtStartup() {
        Duration window = Duration.ofMinutes(15);
        assertThatThrownBy(() -> new AuthThrottleProperties(0, 5, window, 8, window))
                .hasMessageContaining("max-failures-per-email");
        assertThatThrownBy(() -> new AuthThrottleProperties(3, 5, Duration.ZERO, 8, window))
                .hasMessageContaining("failure-window");
        assertThatThrownBy(() -> new AuthThrottleProperties(3, 5, window, 8, Duration.ofMillis(10)))
                .hasMessageContaining("request-window");
    }

    @Test
    void retryAfterIsWholeSecondsRoundedUp() {
        assertThat(new TooManyAttemptsException(Duration.ofMillis(1)).retryAfterSeconds())
                .isEqualTo(1);
        assertThat(new TooManyAttemptsException(Duration.ofMillis(59_001)).retryAfterSeconds())
                .isEqualTo(60);
        assertThat(new TooManyAttemptsException(Duration.ofSeconds(60)).retryAfterSeconds())
                .isEqualTo(60);
    }

    // ---- Helpers --------------------------------------------------------------------------------

    private ResultActions login(String email, String password, String address) throws Exception {
        return mockMvc.perform(post("/auth/login")
                .with(request -> {
                    request.setRemoteAddr(address);
                    return request;
                })
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password)));
    }

    private ResultActions refresh(String address) throws Exception {
        return mockMvc.perform(post("/auth/refresh").with(csrf()).with(request -> {
            request.setRemoteAddr(address);
            return request;
        }));
    }

    private AuthenticationService service(AuthenticationManager manager) {
        return new AuthenticationService(
                manager, jwtService, refreshTokenService, userDetailsService, authThrottle, new AuditLogger());
    }

    private static String withoutTimestamp(String body) {
        // Each response has its own time and request id (LOG-01); everything else must be identical.
        return body.replaceAll("\"(timestamp|requestId)\":\"[^\"]*\"", "");
    }
}
