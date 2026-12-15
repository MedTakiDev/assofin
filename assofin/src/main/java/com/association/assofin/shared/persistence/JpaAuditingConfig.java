package com.association.assofin.shared.persistence;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Turns on Spring Data JPA auditing, which fills the fields of {@link AuditableEntity}.
 *
 * <p>Kept in its own {@code @Configuration} rather than on {@code AssofinApplication} so that slice
 * tests such as {@code @WebMvcTest} do not try to start JPA auditing.
 */
@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "auditingDateTimeProvider", auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    /** The auditor recorded when no user is signed in: startup seeding, scheduled jobs. */
    public static final String SYSTEM_AUDITOR = "system";

    /** One clock for the whole application, in UTC. Tests replace it to control time. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    /**
     * Audit times come from the {@link Clock}, cut to microseconds: PostgreSQL stores microseconds,
     * so the value in memory is the same as the one read back from the database.
     */
    @Bean
    DateTimeProvider auditingDateTimeProvider(Clock clock) {
        return () -> Optional.of(Instant.now(clock).truncatedTo(ChronoUnit.MICROS));
    }

    /** The signed-in user's name (the email for {@code User}), or {@value #SYSTEM_AUDITOR}. */
    @Bean
    AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication instanceof AnonymousAuthenticationToken) {
                return Optional.of(SYSTEM_AUDITOR);
            }
            return Optional.of(authentication.getName());
        };
    }
}
