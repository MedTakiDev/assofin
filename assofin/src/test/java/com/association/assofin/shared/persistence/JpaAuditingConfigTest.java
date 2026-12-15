package com.association.assofin.shared.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAccessor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

/** The time source and the auditor, without Spring or a database. */
class JpaAuditingConfigTest {

    private final JpaAuditingConfig config = new JpaAuditingConfig();
    private final AuditorAware<String> auditor = config.auditorProvider();

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void auditTimesComeFromTheClockCutToMicroseconds() {
        Clock fixed = Clock.fixed(Instant.parse("2030-01-01T10:00:00.123456789Z"), ZoneOffset.UTC);

        TemporalAccessor now = config.auditingDateTimeProvider(fixed).getNow().orElseThrow();

        assertThat(Instant.from(now)).isEqualTo(Instant.parse("2030-01-01T10:00:00.123456Z"));
    }

    @Test
    void theApplicationClockIsUtc() {
        assertThat(config.clock().getZone()).isEqualTo(ZoneOffset.UTC);
    }

    @Test
    void nobodySignedInIsRecordedAsSystem() {
        assertThat(auditor.getCurrentAuditor()).contains(JpaAuditingConfig.SYSTEM_AUDITOR);
    }

    @Test
    void anAnonymousRequestIsRecordedAsSystem() {
        SecurityContextHolder.getContext()
                .setAuthentication(new AnonymousAuthenticationToken(
                        "key", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertThat(auditor.getCurrentAuditor()).contains(JpaAuditingConfig.SYSTEM_AUDITOR);
    }

    @Test
    void aSignedInUserIsRecordedByName() {
        SecurityContextHolder.getContext()
                .setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        "admin@example.org", null, AuthorityUtils.NO_AUTHORITIES));

        assertThat(auditor.getCurrentAuditor()).contains("admin@example.org");
    }
}
