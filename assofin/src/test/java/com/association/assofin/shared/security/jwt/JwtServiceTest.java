package com.association.assofin.shared.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.shared.security.AuthenticatedUser;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.IncorrectClaimException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Date;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** SEC-09: what the token contains, and every way a token is refused. No Spring context. */
class JwtServiceTest {

    private static final String KEY = Base64.getEncoder().encodeToString("a-32-byte-test-only-signing-key!".getBytes());
    private static final String OTHER_KEY =
            Base64.getEncoder().encodeToString("another-32-byte-test-signing-key".getBytes());
    private static final Instant T0 = Instant.parse("2026-12-25T10:00:00Z");
    private static final Duration LIFETIME = Duration.ofMinutes(15);

    private static final AuthenticatedUser JANE =
            new AuthenticatedUser(1L, "jane@example.org", "Jane", "Doe", "hash", true, false, Set.of());

    private static JwtService service(String key, String issuer, String audience, Instant now) {
        return new JwtService(
                new JwtProperties(key, LIFETIME, issuer, audience, Duration.ofSeconds(30)),
                Clock.fixed(now, ZoneOffset.UTC));
    }

    private static JwtService at(Instant now) {
        return service(KEY, "assofin", "assofin-web", now);
    }

    @Test
    void aFreshTokenIsValidForItsUser() {
        String token = at(T0).generateToken(JANE);

        assertThat(at(T0).extractUsername(token)).isEqualTo("jane@example.org");
        assertThat(at(T0).isTokenValid(token, JANE)).isTrue();
    }

    @Test
    void theTokenCarriesIdentityOnly() {
        var claims = at(T0).parse(at(T0).generateToken(JANE));

        assertThat(claims.getSubject()).isEqualTo("jane@example.org");
        assertThat(claims.getIssuer()).isEqualTo("assofin");
        assertThat(claims.getAudience()).containsExactly("assofin-web");
        assertThat(claims.getId()).isNotBlank();
        assertThat(claims.getIssuedAt().toInstant()).isEqualTo(T0);
        assertThat(claims.getExpiration().toInstant()).isEqualTo(T0.plus(LIFETIME));
        // a JWT is readable by whoever holds it: no authorities, no personal data
        assertThat(claims).doesNotContainKeys("authorities", "fullname");
        assertThat(claims.keySet()).containsExactlyInAnyOrder("jti", "iss", "aud", "sub", "iat", "exp");
    }

    @Test
    void everyTokenHasItsOwnId() {
        JwtService jwt = at(T0);
        assertThat(jwt.parse(jwt.generateToken(JANE)).getId())
                .isNotEqualTo(jwt.parse(jwt.generateToken(JANE)).getId());
    }

    @Test
    void anExpiredTokenIsRefused() {
        String token = at(T0).generateToken(JANE);
        Instant afterSkew = T0.plus(LIFETIME).plusSeconds(31);

        assertThatThrownBy(() -> at(afterSkew).extractUsername(token)).isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void aSmallClockDifferenceIsTolerated() {
        String token = at(T0).generateToken(JANE);
        Instant withinSkew = T0.plus(LIFETIME).plusSeconds(29);

        assertThat(at(withinSkew).extractUsername(token)).isEqualTo("jane@example.org");
    }

    @Test
    void aTokenSignedWithAnotherKeyIsRefused() {
        String token = service(OTHER_KEY, "assofin", "assofin-web", T0).generateToken(JANE);

        assertThatThrownBy(() -> at(T0).extractUsername(token)).isInstanceOf(SignatureException.class);
    }

    @Test
    void aTokenFromAnotherIssuerIsRefusedEvenWithTheSameKey() {
        String token = service(KEY, "another-app", "assofin-web", T0).generateToken(JANE);

        assertThatThrownBy(() -> at(T0).extractUsername(token)).isInstanceOf(IncorrectClaimException.class);
    }

    @Test
    void aTokenForAnotherAudienceIsRefusedEvenWithTheSameKey() {
        String token = service(KEY, "assofin", "another-client", T0).generateToken(JANE);

        assertThatThrownBy(() -> at(T0).extractUsername(token)).isInstanceOf(IncorrectClaimException.class);
    }

    @Test
    void aTokenWithoutIssuerIsRefused() {
        // Signed with the right key but made without iss/aud, like the tokens issued before SEC-09.
        String token = Jwts.builder()
                .subject("jane@example.org")
                .expiration(Date.from(T0.plus(LIFETIME)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(KEY)))
                .compact();

        assertThatThrownBy(() -> at(T0).extractUsername(token)).isInstanceOf(io.jsonwebtoken.JwtException.class);
    }

    @Test
    void garbageIsRefused() {
        assertThatThrownBy(() -> at(T0).extractUsername("not-a-jwt")).isInstanceOf(MalformedJwtException.class);
    }

    @Test
    void aTokenForSomeoneElseIsNotValidForThisUser() {
        var john = new AuthenticatedUser(2L, "john@example.org", null, null, "hash", true, false, Set.of());

        assertThat(at(T0).isTokenValid(at(T0).generateToken(JANE), john)).isFalse();
    }

    @ParameterizedTest(name = "a {0}-byte key stops the startup")
    @ValueSource(ints = {16, 31})
    void aKeyUnder256BitsStopsTheStartup(int bytes) {
        String shortKey = Base64.getEncoder().encodeToString(new byte[bytes]);

        assertThatThrownBy(() -> service(shortKey, "assofin", "assofin-web", T0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("at least 256 bits")
                .hasMessageContaining("was " + bytes + " bytes");
    }

    @Test
    void aKeyThatIsNotBase64StopsTheStartup() {
        assertThatThrownBy(() -> service("not base64 !!!", "assofin", "assofin-web", T0))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not valid Base64");
    }

    @Test
    void thePropertiesNeverPrintTheKey() {
        assertThat(new JwtProperties(KEY, LIFETIME, "assofin", "assofin-web", null).toString())
                .doesNotContain(KEY)
                .contains("clockSkew=PT30S");
    }
}
