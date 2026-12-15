package com.association.assofin.shared.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.role.entity.Role;
import com.association.assofin.role.repository.RoleRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

/**
 * JPA auditing on a real PostgreSQL, with a clock the test controls. Not transactional: each save
 * commits, and the reload reads what the database really stored.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class AuditingTest {

    /** Has microseconds on purpose: they must survive the round trip to the database. */
    private static final Instant T0 = Instant.parse("2030-01-01T10:00:00.123456Z");

    private static final Instant T1 = T0.plus(Duration.ofMinutes(5));

    @TestConfiguration
    static class ClockConfig {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(T0);
        }
    }

    @Autowired
    private MutableClock clock;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void anInsertRecordsTheTimeAndSystemAsAuthor() {
        clock.set(T0);
        Long id = roleRepository.save(Role.named(uniqueName())).getId();

        Role saved = roleRepository.findById(id).orElseThrow();
        assertThat(saved.getCreatedAt()).isEqualTo(T0);
        assertThat(saved.getUpdatedAt()).as("set on insert too").isEqualTo(T0);
        assertThat(saved.getCreatedBy()).isEqualTo(JpaAuditingConfig.SYSTEM_AUDITOR);
        assertThat(saved.getUpdatedBy()).isEqualTo(JpaAuditingConfig.SYSTEM_AUDITOR);
    }

    @Test
    void anUpdateChangesOnlyTheUpdatedFieldsAndRecordsTheSignedInUser() {
        clock.set(T0);
        Long id = roleRepository.save(Role.named(uniqueName())).getId();

        clock.set(T1);
        signIn("admin@example.org");
        Role role = roleRepository.findById(id).orElseThrow();
        role.rename(uniqueName());
        roleRepository.save(role);

        Role updated = roleRepository.findById(id).orElseThrow();
        assertThat(updated.getCreatedAt()).as("never changes").isEqualTo(T0);
        assertThat(updated.getCreatedBy()).as("never changes").isEqualTo(JpaAuditingConfig.SYSTEM_AUDITOR);
        assertThat(updated.getUpdatedAt()).isEqualTo(T1);
        assertThat(updated.getUpdatedBy()).isEqualTo("admin@example.org");
    }

    /** These column names and types are fixed in the Flyway baseline (PER-01). */
    @Test
    void auditTimesAreStoredWithTimeZoneInEveryTable() {
        List<String> types = jdbc.queryForList(
                "select distinct data_type from information_schema.columns"
                        + " where column_name in ('created_at', 'updated_at')"
                        + " and table_name in ('role', 'permission', 'role_permission', 'users')",
                String.class);
        assertThat(types).containsExactly("timestamp with time zone");

        Integer auditColumns = jdbc.queryForObject(
                "select count(*) from information_schema.columns"
                        + " where column_name in ('created_at', 'created_by', 'updated_at', 'updated_by')"
                        + " and table_name in ('role', 'permission', 'role_permission', 'users')",
                Integer.class);
        assertThat(auditColumns).as("4 columns in 4 tables").isEqualTo(16);
    }

    private static void signIn(String name) {
        SecurityContextHolder.getContext()
                .setAuthentication(
                        UsernamePasswordAuthenticationToken.authenticated(name, null, AuthorityUtils.NO_AUTHORITIES));
    }

    private static String uniqueName() {
        return "AUDIT_TEST_" + UUID.randomUUID();
    }

    /** A clock that stays at the instant the test sets. */
    static final class MutableClock extends Clock {
        private volatile Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        void set(Instant instant) {
            this.now = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
