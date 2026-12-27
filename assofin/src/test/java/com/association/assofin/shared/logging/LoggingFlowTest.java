package com.association.assofin.shared.logging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.role.dto.request.CreateRoleRequestDTO;
import com.association.assofin.role.service.RoleService;
import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import com.association.assofin.shared.security.refresh.RefreshTokenReuseDetectedEvent;
import com.association.assofin.user.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * LOG-01 end to end: request ids, the audit trail, and what must never appear in the output. The
 * output is the console, as captured by Spring Boot; the test profile writes text lines.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
@Import({TestcontainersConfiguration.class, LoggingFlowTest.Failing.class})
class LoggingFlowTest {

    private static final String ADMIN_EMAIL = "admin@test.local";
    private static final String ADMIN_PASSWORD = "test-admin-password";
    private static final String UUID_PATTERN = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";

    /** A test-only endpoint that fails the way a bug does. */
    @RestController
    static class Failing {
        @GetMapping("/test-only/failure")
        String fail() {
            throw new IllegalStateException("internal detail that must stay in the log");
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthCookieProperties accessCookie;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleService roleService;

    @Autowired
    private TransactionTemplate transactions;

    @Autowired
    private ApplicationEventPublisher events;

    // ---- Request id -----------------------------------------------------------------------------

    @Test
    void everyResponseHasARequestIdAndAnErrorBodyQuotesIt() throws Exception {
        MockHttpServletResponse response = mockMvc.perform(get("/roles"))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse();

        String requestId = response.getHeader("X-Request-Id");
        assertThat(requestId).matches(UUID_PATTERN);
        assertThat(response.getContentAsString()).contains("\"requestId\":\"" + requestId + "\"");
        // Removed when the request ends: the thread will serve other requests.
        assertThat(MDC.get("requestId")).isNull();
        assertThat(MDC.get("userId")).isNull();
    }

    @Test
    void aValidIncomingRequestIdIsKeptAndAnInvalidOneReplaced() throws Exception {
        mockMvc.perform(get("/roles").header("X-Request-Id", "front-end-1234abcd"))
                .andExpect(header().string("X-Request-Id", "front-end-1234abcd"))
                .andExpect(jsonPath("$.requestId").value("front-end-1234abcd"));

        for (String invalid : new String[] {"short", "has spaces in it", "x".repeat(65), "evil\r\nINFO fake"}) {
            mockMvc.perform(get("/roles").header("X-Request-Id", invalid))
                    .andExpect(header().string("X-Request-Id", org.hamcrest.Matchers.matchesPattern(UUID_PATTERN)));
        }
    }

    @Test
    void theFrontEndMayReadTheRequestIdHeader() throws Exception {
        mockMvc.perform(get("/roles").header(HttpHeaders.ORIGIN, "http://localhost:4200"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "X-Request-Id"));
    }

    @Test
    void anUnexpectedErrorIsLoggedOnceWithItsStackTraceUnderTheRequestId(CapturedOutput output) throws Exception {
        Cookie admin = loginAsAdmin();

        MockHttpServletResponse response = mockMvc.perform(
                        get("/test-only/failure").cookie(admin))
                .andExpect(status().isInternalServerError())
                .andReturn()
                .getResponse();

        String requestId = response.getHeader("X-Request-Id");
        assertThat(response.getContentAsString())
                .contains("\"errorId\":\"" + requestId + "\"", "\"requestId\":\"" + requestId + "\"")
                .doesNotContain("internal detail");
        long errorLines = lines(output)
                .filter(line -> line.contains(" ERROR ") && line.contains(requestId))
                .count();
        assertThat(errorLines).isEqualTo(1);
        assertThat(output.getOut())
                .contains("java.lang.IllegalStateException: internal detail that must stay in the log");
    }

    // ---- Audit trail ----------------------------------------------------------------------------

    @Test
    void aFailedLoginIsAuditedWithAMaskedEmailAndNeverThePassword(CapturedOutput output) throws Exception {
        login(ADMIN_EMAIL, "Wrong-Guess-123").andExpect(status().isUnauthorized());

        assertThat(auditLine(output, "LOGIN_FAILURE"))
                .contains("outcome=FAILURE", "maskedEmail=a***@test.local", "reason=BAD_CREDENTIALS", "clientIp=");
        assertThat(output.getOut()).doesNotContain("Wrong-Guess-123").doesNotContain(ADMIN_EMAIL);
    }

    @Test
    void aSuccessfulLoginIsAuditedWithTheUserIdAndNoTokenAppears(CapturedOutput output) throws Exception {
        Cookie admin = loginAsAdmin();

        assertThat(auditLine(output, "LOGIN_SUCCESS")).contains("outcome=SUCCESS", "actorId=", "a***@test.local");
        assertThat(output.getOut())
                .doesNotContain(admin.getValue())
                .doesNotContain(ADMIN_PASSWORD)
                .doesNotContain(ADMIN_EMAIL);
    }

    @Test
    void aMemberWithoutPermissionIsAuditedAsAccessDeniedAndItsLinesCarryItsId(CapturedOutput output) throws Exception {
        String email = "member-" + UUID.randomUUID() + "@test.local";
        Cookie admin = loginAsAdmin();
        String created = mockMvc.perform(post("/users")
                        .with(csrf())
                        .cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstname": "Mia", "lastname": "Member", "email": "%s",
                                 "password": "Member-Password-2026", "roleId": %d, "enabled": true}""".formatted(email, userRoleId())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        long memberId = ((Number) JsonPath.read(created, "$.id")).longValue();
        // The actor is the admin who made the request, read from the session, not from the body.
        assertThat(auditLine(output, "USER_CREATED"))
                .contains("actorId=" + adminId(), "targetId=" + memberId, "role=USER")
                .doesNotContain("Member-Password-2026")
                .doesNotContain(email);
        Cookie access = login(email, "Member-Password-2026")
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie(accessCookie.name());

        mockMvc.perform(get("/roles").cookie(access)).andExpect(status().isForbidden());

        assertThat(auditLine(output, "ACCESS_DENIED"))
                .contains("actorId=" + memberId, "method=GET", "path=/roles")
                .contains("[user=" + memberId + "]");
        assertThat(output.getOut()).doesNotContain(email).doesNotContain("Member-Password-2026");
    }

    @Test
    void aStolenRefreshTokenIsAudited(CapturedOutput output) {
        events.publishEvent(new RefreshTokenReuseDetectedEvent(4242L, "session-abc", Instant.now()));

        assertThat(auditLine(output, "REFRESH_TOKEN_REUSE_DETECTED"))
                .contains("outcome=FAILURE", "actorId=4242", "targetId=session-abc", "reason=SESSION_ENDED");
    }

    @Test
    void aChangeRolledBackIsNeverReportedAsDone(CapturedOutput output) {
        String rolledBack = "ROLLED_BACK_" + Math.abs(UUID.randomUUID().getLeastSignificantBits() % 100000);
        String committed = "COMMITTED_" + Math.abs(UUID.randomUUID().getLeastSignificantBits() % 100000);

        transactions.executeWithoutResult(status -> {
            roleService.save(new CreateRoleRequestDTO(rolledBack, Set.of()));
            status.setRollbackOnly();
        });
        roleService.save(new CreateRoleRequestDTO(committed, Set.of()));

        assertThat(output.getOut()).doesNotContain("name=" + rolledBack);
        assertThat(auditLine(output, "ROLE_CREATED")).contains("name=" + committed, "permissions=");
    }

    // ---- Helpers --------------------------------------------------------------------------------

    private Cookie loginAsAdmin() throws Exception {
        return login(ADMIN_EMAIL, ADMIN_PASSWORD)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getCookie(accessCookie.name());
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"%s\", \"password\": \"%s\"}".formatted(email, password)));
    }

    private long adminId() {
        return userRepository.findByEmail(ADMIN_EMAIL).orElseThrow().getId();
    }

    private long userRoleId() {
        return roleService.findByName("USER").getId();
    }

    private static String auditLine(CapturedOutput output, String event) {
        return lines(output)
                .filter(line -> line.contains("AUDIT") && line.contains("event=" + event + " "))
                .reduce((first, second) -> second) // the latest
                .orElseThrow(() -> new AssertionError("No AUDIT line for " + event));
    }

    private static java.util.stream.Stream<String> lines(CapturedOutput output) {
        return Arrays.stream(output.getOut().split("\\R"));
    }
}
