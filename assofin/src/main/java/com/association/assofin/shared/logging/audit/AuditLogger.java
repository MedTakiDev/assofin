package com.association.assofin.shared.logging.audit;

import com.association.assofin.shared.logging.LogSanitizer;
import com.association.assofin.shared.logging.RequestCorrelationFilter;
import com.association.assofin.shared.security.AuthenticatedUser;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * The audit trail (LOG-01): one line per security-relevant event, on the logger named {@code AUDIT},
 * so it can be routed, kept and alerted on apart from the diagnostic logs.
 *
 * <pre>
 * audit.failure(AuditEvent.LOGIN_FAILURE).email(submitted).reason("BAD_CREDENTIALS").warn();
 * </pre>
 *
 * Each line has the fields {@code event, outcome, actorId, targetId, maskedEmail, clientIp, reason}
 * (those that apply) plus any {@link Entry#with detail}. They are SLF4J key/value pairs named
 * {@code audit.<field>}, so production's JSON logs have them under {@code audit}: ECS reserves
 * top-level names such as {@code event} (an object), and an ECS index would reject a plain string
 * there. They are also in the message, for the text logs. The request id and the user id come from
 * the logging context, like on every other line.
 *
 * <p><b>Never add a field named like a logging-context entry</b> ({@code requestId}, {@code userId}):
 * Spring Boot's JSON writer refuses a name written twice, and Logback then drops the whole line
 * without a word. {@code AuditLoggerTest} checks it.
 *
 * <ul>
 *   <li>The actor is the signed-in user unless given: no call site has to look it up.
 *   <li>Emails are masked and every value is sanitized ({@link LogSanitizer}). Never pass a password,
 *       a token or a request body.
 *   <li>Inside a database transaction, the line is written <b>after the commit</b>: a change that was
 *       rolled back is not reported as done.
 * </ul>
 */
@Component
public class AuditLogger {

    public enum Outcome {
        SUCCESS,
        FAILURE
    }

    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");
    private static final String FIELD_PREFIX = "audit.";

    public Entry success(AuditEvent event) {
        return new Entry(event, Outcome.SUCCESS);
    }

    public Entry failure(AuditEvent event) {
        return new Entry(event, Outcome.FAILURE);
    }

    /** One audit line being built; finish it with {@link #info()} or {@link #warn()}. */
    public static final class Entry {

        private final Map<String, String> fields = new LinkedHashMap<>();
        private @Nullable Long actorId;

        private Entry(AuditEvent event, Outcome outcome) {
            fields.put("event", event.name());
            fields.put("outcome", outcome.name());
        }

        /** The user who acted, when it isn't the signed-in one (a login, for instance). */
        public Entry actor(long userId) {
            this.actorId = userId;
            return this;
        }

        public Entry target(Object targetId) {
            return put("targetId", String.valueOf(targetId));
        }

        /** Masked before it is stored: {@code j***@domain.com}. */
        public Entry email(@Nullable String email) {
            return put("maskedEmail", LogSanitizer.maskEmail(email));
        }

        /** A failure category such as {@code BAD_CREDENTIALS}: never the submitted value. */
        public Entry reason(String reason) {
            return put("reason", reason);
        }

        public Entry with(String key, @Nullable Object value) {
            return put(key, String.valueOf(value));
        }

        public void info() {
            write(Level.INFO);
        }

        public void warn() {
            write(Level.WARN);
        }

        private Entry put(String key, String value) {
            fields.put(key, LogSanitizer.sanitize(value));
            return this;
        }

        private void write(Level level) {
            Map<String, String> line = new LinkedHashMap<>();
            line.put("event", fields.get("event"));
            line.put("outcome", fields.get("outcome"));
            Long actor = actorId != null ? actorId : signedInUserId();
            if (actor != null) {
                line.put("actorId", actor.toString());
            }
            line.putAll(fields);
            String clientIp = clientIp();
            if (clientIp != null) {
                line.put("clientIp", clientIp);
            }
            line.remove(RequestCorrelationFilter.REQUEST_ID);
            line.remove(RequestCorrelationFilter.USER_ID);

            // Captured now (the request's security context), written now or after the commit, still
            // inside the request, so the logging context still holds its request id.
            Runnable emit = () -> {
                LoggingEventBuilder builder = AUDIT.atLevel(level);
                line.forEach((key, value) -> builder.addKeyValue(FIELD_PREFIX + key, value));
                builder.log(line.entrySet().stream()
                        .map(entry -> entry.getKey() + "=" + entry.getValue())
                        .collect(Collectors.joining(" ")));
            };
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        emit.run();
                    }
                });
            } else {
                emit.run();
            }
        }

        private static @Nullable Long signedInUserId() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return authentication != null && authentication.getPrincipal() instanceof AuthenticatedUser user
                    ? user.id()
                    : null;
        }

        /** The address the server sees; behind a proxy, see {@code server.forward-headers-strategy}. */
        private static @Nullable String clientIp() {
            return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes
                    ? attributes.getRequest().getRemoteAddr()
                    : null;
        }
    }
}
