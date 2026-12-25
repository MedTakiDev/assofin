package com.association.assofin.shared.security.refresh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import org.junit.jupiter.api.Test;

/** A wrong refresh-token setting stops the startup with a message naming it (AUTH-01). */
class RefreshTokenPropertiesTest {

    private static final Duration IDLE = Duration.ofHours(8);
    private static final Duration ABSOLUTE = Duration.ofDays(7);
    private static final Duration GRACE = Duration.ofSeconds(10);

    @Test
    void theDefaultsAreValid() {
        var properties = new RefreshTokenProperties("__Secure-refresh_token", "/api/v1/auth", IDLE, ABSOLUTE, GRACE);

        assertThat(properties.idleTtl()).isEqualTo(IDLE);
    }

    @Test
    void theHostPrefixIsRefusedBecauseItForcesPathSlash() {
        assertThatThrownBy(() -> new RefreshTokenProperties("__Host-refresh", "/api/v1/auth", IDLE, ABSOLUTE, GRACE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("__Secure-");
    }

    @Test
    void anIdleLifetimeLongerThanTheSessionIsRefused() {
        assertThatThrownBy(() -> new RefreshTokenProperties("r", "/api/v1/auth", Duration.ofDays(8), ABSOLUTE, GRACE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("idle-ttl");
    }

    @Test
    void aZeroLifetimeOrANegativeGraceIsRefused() {
        assertThatThrownBy(() -> new RefreshTokenProperties("r", "/api/v1/auth", Duration.ZERO, ABSOLUTE, GRACE))
                .hasMessageContaining("idle-ttl must be positive");
        assertThatThrownBy(
                        () -> new RefreshTokenProperties("r", "/api/v1/auth", IDLE, ABSOLUTE, Duration.ofSeconds(-1)))
                .hasMessageContaining("reuse-grace");
    }

    @Test
    void aRelativePathIsRefused() {
        assertThatThrownBy(() -> new RefreshTokenProperties("r", "api/v1/auth", IDLE, ABSOLUTE, GRACE))
                .hasMessageContaining("cookie-path");
    }
}
