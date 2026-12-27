package com.association.assofin.shared.logging;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.user.dto.request.CreateUserRequestDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** LOG-01: what may reach a log line. */
class LogSanitizerTest {

    @Test
    void anEmailKeepsItsFirstLetterAndItsDomain() {
        assertThat(LogSanitizer.maskEmail("john.doe@domain.com")).isEqualTo("j***@domain.com");
        assertThat(LogSanitizer.maskEmail("  a@b.org ")).isEqualTo("a***@b.org");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "no-at-sign", "@domain.com", "john@", "a@b@c.org"})
    void anythingElseIsFullyHidden(String value) {
        assertThat(LogSanitizer.maskEmail(value)).isEqualTo("***");
    }

    @Test
    void lineBreaksAreRemovedSoAValueCanNotForgeALogLine() {
        assertThat(LogSanitizer.sanitize("admin\r\n2026-12-26 INFO fake line"))
                .isEqualTo("admin2026-12-26 INFO fake line");
        assertThat(LogSanitizer.maskEmail("x@evil.org\nAUDIT event=LOGIN_SUCCESS"))
                .isEqualTo("x***@evil.orgAUDIT event=LOGIN_SUCCESS")
                .doesNotContain("\n");
    }

    @Test
    void longValuesAreCut() {
        assertThat(LogSanitizer.sanitize("x".repeat(500))).hasSize(200);
        assertThat(LogSanitizer.sanitize(null)).isNull();
    }

    @Test
    void theLoginRequestNeverPrintsItsPassword() {
        String printed = new AuthenticationRequestDTO("jane.doe@example.org", "S3cret-Pa55word").toString();

        assertThat(printed)
                .doesNotContain("S3cret-Pa55word")
                .doesNotContain("jane.doe@")
                .contains("j***@example.org");
    }

    @Test
    void theUserCreationRequestNeverPrintsItsPasswordOrNames() {
        String printed = new CreateUserRequestDTO(
                        "Jane", "Doe", "jane.doe@example.org", "S3cret-Pa55word-long", 2L, true)
                .toString();

        assertThat(printed)
                .doesNotContain("S3cret-Pa55word-long")
                .doesNotContain("Jane")
                .doesNotContain("jane.doe@")
                .contains("j***@example.org", "roleId=2", "enabled=true");
    }
}
