package com.association.assofin.shared.security.password;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.shared.security.SecurityBeansConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordPolicyTest {

    private final PasswordPolicyValidator validator = new PasswordPolicyValidator();

    @ParameterizedTest
    @ValueSource(ints = {12, 40, 72})
    void acceptsTwelveCharactersUpToSeventyTwoBytes(int length) {
        assertThat(validator.isValid("a".repeat(length), null)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 11, 73, 200})
    void rejectsShorterOrLonger(int length) {
        assertThat(validator.isValid("a".repeat(length), null)).isFalse();
    }

    /** BCrypt counts bytes, not characters: 20 emoji are 20 characters but 80 bytes. */
    @Test
    void theUpperLimitIsInUtf8Bytes() {
        String emoji = "🔒"; // one character, 4 bytes in UTF-8
        assertThat(validator.isValid(emoji.repeat(18), null)).as("72 bytes").isTrue();
        assertThat(validator.isValid(emoji.repeat(20), null)).as("80 bytes").isFalse();
    }

    @Test
    void theLowerLimitIsInCharactersNotChars() {
        String emoji = "🔒"; // 2 Java chars, 1 character
        assertThat(validator.isValid(emoji.repeat(11), null))
                .as("11 characters, 22 chars")
                .isFalse();
        assertThat(validator.isValid(emoji.repeat(12), null)).isTrue();
    }

    @Test
    void nullIsLeftToNotBlank() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @Test
    void newHashesNameTheirAlgorithm() {
        PasswordEncoder encoder = new SecurityBeansConfig().passwordEncoder();

        String hash = encoder.encode("a-long-enough-password");

        assertThat(hash).startsWith("{bcrypt}$2");
        assertThat(encoder.matches("a-long-enough-password", hash)).isTrue();
    }

    @Test
    void hashesWrittenBeforeTheDelegatingEncoderStillMatch() {
        String legacyHash = new BCryptPasswordEncoder(4).encode("a-long-enough-password"); // no {bcrypt} prefix

        PasswordEncoder encoder = new SecurityBeansConfig().passwordEncoder();

        assertThat(encoder.matches("a-long-enough-password", legacyHash)).isTrue();
        assertThat(encoder.matches("another-password", legacyHash)).isFalse();
    }
}
