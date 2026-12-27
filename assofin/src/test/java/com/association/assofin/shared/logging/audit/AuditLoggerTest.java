package com.association.assofin.shared.logging.audit;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.association.assofin.shared.logging.RequestCorrelationFilter;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

/** The audit line's fields, as a JSON log would get them (LOG-01). */
class AuditLoggerTest {

    private final AuditLogger audit = new AuditLogger();
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
    private final Logger auditLogger = (Logger) LoggerFactory.getLogger("AUDIT");

    @BeforeEach
    void capture() {
        appender.start();
        auditLogger.addAppender(appender);
    }

    @AfterEach
    void release() {
        auditLogger.detachAppender(appender);
        MDC.clear();
    }

    @Test
    void theFieldsAreKeyValuePairsWithAMaskedEmail() {
        audit.failure(AuditEvent.LOGIN_FAILURE)
                .email("jane.doe@example.org")
                .reason("BAD_CREDENTIALS")
                .warn();

        ILoggingEvent line = appender.list.getFirst();
        assertThat(line.getLevel().toString()).isEqualTo("WARN");
        // Under audit.: ECS reserves top-level names such as event (an object).
        assertThat(keys(line)).containsExactly("audit.event", "audit.outcome", "audit.maskedEmail", "audit.reason");
        assertThat(line.getFormattedMessage())
                .isEqualTo("event=LOGIN_FAILURE outcome=FAILURE maskedEmail=j***@example.org reason=BAD_CREDENTIALS");
    }

    /**
     * Regression: with the request id both in the logging context and in the line's fields, Spring
     * Boot's JSON writer refused the duplicate name and Logback dropped every audit line of a request.
     */
    @Test
    void noFieldRepeatsALoggingContextEntry() {
        MDC.put(RequestCorrelationFilter.REQUEST_ID, "front-end-1234abcd");
        MDC.put(RequestCorrelationFilter.USER_ID, "7");

        audit.success(AuditEvent.USER_CREATED)
                .actor(7)
                .target(42)
                .with("requestId", "forged")
                .with("userId", "forged")
                .info();

        ILoggingEvent line = appender.list.getFirst();
        assertThat(keys(line))
                .noneMatch(key -> key.endsWith(RequestCorrelationFilter.REQUEST_ID)
                        || key.endsWith(RequestCorrelationFilter.USER_ID));
        assertThat(line.getMDCPropertyMap()).containsEntry(RequestCorrelationFilter.REQUEST_ID, "front-end-1234abcd");
    }

    @Test
    void valuesAreSanitized() {
        audit.failure(AuditEvent.ACCESS_DENIED)
                .with("path", "/roles\r\nevent=LOGIN_SUCCESS")
                .warn();

        assertThat(appender.list.getFirst().getFormattedMessage())
                .doesNotContain("\n")
                .doesNotContain("\r");
    }

    private static List<String> keys(ILoggingEvent line) {
        return line.getKeyValuePairs().stream().map(pair -> pair.key).toList();
    }
}
