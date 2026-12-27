package com.association.assofin.shared.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.shared.security.AuthenticatedUser;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.IncorrectClaimException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * SEC-09: what the access token contains, and every way it is refused. AUTH-02: the same for the
 * refresh token, and that neither kind is ever accepted as the other. No Spring context.
 */
class JwtServiceTest {

    private static final String REFRESH_KEY =
            Base64.getEncoder().encodeToString("a-32-byte-test-only-refresh-key!".getBytes());
    private static final Instant SESSION_END = Instant.parse("2027-01-01T10:00:00Z");

    private static final String KEY = Base64.getEncoder().encodeToString("a-32-byte-test-only-signing-key!".getBytes());
    private static final String OTHER_KEY =
            Base64.getEncoder().encodeToString("another-32-byte-test-signing-key".getBytes());
    private static final Instant T0 = Instant.parse("2026-12-25T10:00:00Z");
    private static final Duration LIFETIME = Duration.ofMinutes(15);

    private static final AuthenticatedUser JANE =
            new AuthenticatedUser(1L, "jane@example.org", "Jane", "Doe", "hash", true, false, Set.of());

    private static JwtService service(String key, String issuer, String audience, Instant now) {
        return new JwtService(
                new JwtProperties(key, LIFETIME, issuer, audience, Duration.ofSeconds(30), REFRESH_KEY, null),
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

    /**
     * GHSA-j78m-9g88-c867 (JJWT up to 0.13.0, no fixed version yet): a compressed JWE that inflates
     * to hundreds of megabytes once decrypted. Not reachable here: both parsers only verify
     * signatures (verifyWith, never decryptWith or a key locator), so a JWE is refused before it is
     * decrypted, and so before it is decompressed. The exception kept in osv-scanner.toml relies on
     * this test.
     */
    @Test
    void anEncryptedCompressedTokenIsRefusedBeforeItIsDecompressed() {
        java.security.KeyPair attacker = Jwts.SIG.RS256.keyPair().build();
        byte[] inflatesTo20Megabytes = new byte[20 * 1024 * 1024];
        String jwe = Jwts.builder()
                .content(inflatesTo20Megabytes)
                .compressWith(Jwts.ZIP.DEF)
                .encryptWith(attacker.getPublic(), Jwts.KEY.RSA_OAEP_256, Jwts.ENC.A256GCM)
                .compact();
        assertThat(jwe.length()).as("small on the wire").isLessThan(200_000);
        // Control: a parser that can decrypt it does inflate it, so the refusal below is the point.
        byte[] inflated = Jwts.parser()
                .decryptWith(attacker.getPrivate())
                .build()
                .parseEncryptedContent(jwe)
                .getPayload();
        assertThat(inflated).hasSize(inflatesTo20Megabytes.length);

        assertThatThrownBy(() -> at(T0).extractUsername(jwe))
                .isInstanceOf(UnsupportedJwtException.class)
                .hasMessageContaining("JWE");
        assertThatThrownBy(() -> at(T0).validateRefreshToken(jwe)).isInstanceOf(JwtException.class);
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
        assertThat(new JwtProperties(KEY, LIFETIME, "assofin", "assofin-web", null, REFRESH_KEY, null).toString())
                .doesNotContain(KEY)
                .doesNotContain(REFRESH_KEY)
                .contains("clockSkew=PT30S")
                .contains("refreshAudience=assofin-refresh");
    }

    // ---------------------------------------------------------------------------------------------
    // Refresh token (AUTH-02)
    // ---------------------------------------------------------------------------------------------

    private static final RefreshTokenClaims CLAIMS =
            new RefreshTokenClaims("jane@example.org", "session-1", 5, "token-5", SESSION_END);

    @Test
    void aRefreshTokenRoundTrips() {
        String token = at(T0).generateRefreshToken(CLAIMS);

        assertThat(at(T0).validateRefreshToken(token)).isEqualTo(CLAIMS);
    }

    @Test
    void aRefreshTokenIsTypedAndCarriesTheSessionNotTheUserId() {
        var jws = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(REFRESH_KEY)))
                .clock(() -> Date.from(T0))
                .build()
                .parseSignedClaims(at(T0).generateRefreshToken(CLAIMS));

        assertThat(jws.getHeader().getType()).isEqualTo("rt+jwt");
        assertThat(jws.getHeader().getAlgorithm()).isEqualTo("HS256");
        assertThat(jws.getPayload().keySet())
                .containsExactlyInAnyOrder("jti", "iss", "aud", "sub", "sid", "version", "iat", "exp");
        assertThat(jws.getPayload().getAudience()).containsExactly("assofin-refresh");
        assertThat(jws.getPayload().getExpiration().toInstant()).isEqualTo(SESSION_END);
    }

    @Test
    void anAccessTokenIsNeverAcceptedAsARefreshToken() {
        String access = at(T0).generateToken(JANE);

        assertThatThrownBy(() -> at(T0).validateRefreshToken(access)).isInstanceOf(SignatureException.class);
    }

    @Test
    void aRefreshTokenIsNeverAcceptedAsAnAccessToken() {
        String refresh = at(T0).generateRefreshToken(CLAIMS);

        assertThatThrownBy(() -> at(T0).extractUsername(refresh)).isInstanceOf(SignatureException.class);
    }

    @Test
    void aTamperedRefreshTokenIsRefused() {
        String[] parts = at(T0).generateRefreshToken(CLAIMS).split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1])).replace("\"version\":5", "\"version\":6");
        String tampered = parts[0] + "."
                + Base64.getUrlEncoder().withoutPadding().encodeToString(payload.getBytes()) + "." + parts[2];

        assertThatThrownBy(() -> at(T0).validateRefreshToken(tampered)).isInstanceOf(SignatureException.class);
    }

    @Test
    void aRefreshTokenIsRefusedAfterItsEndWithoutClockTolerance() {
        String token = at(T0).generateRefreshToken(CLAIMS);

        assertThat(at(SESSION_END).validateRefreshToken(token)).isEqualTo(CLAIMS);
        // The access token has 30 s of tolerance; the refresh token none: its exp is the session's end.
        assertThatThrownBy(() -> at(SESSION_END.plusSeconds(1)).validateRefreshToken(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void aRefreshSignedTokenWithoutTheRefreshTypeIsRefused() {
        String untyped = refreshSigned(null, validRefreshClaims());

        assertThatThrownBy(() -> at(T0).validateRefreshToken(untyped)).isInstanceOf(UnsupportedJwtException.class);
    }

    @Test
    void aRefreshSignedTokenForTheAccessAudienceIsRefused() {
        Map<String, Object> claims = validRefreshClaims();
        claims.put("aud", "assofin-web");

        assertThatThrownBy(() -> at(T0).validateRefreshToken(refreshSigned("rt+jwt", claims)))
                .isInstanceOf(IncorrectClaimException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "9007199254740992", "\"5\"", "5.5"})
    void aRefreshTokenWithAnInvalidVersionIsRefused(String version) {
        Map<String, Object> claims = validRefreshClaims();
        claims.put(
                "version",
                version.startsWith("\"")
                        ? version.substring(1, version.length() - 1)
                        : version.contains(".")
                                ? (Object) Double.parseDouble(version)
                                : (Object) Long.parseLong(version));

        assertThatThrownBy(() -> at(T0).validateRefreshToken(refreshSigned("rt+jwt", claims)))
                .isInstanceOf(MalformedJwtException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"sid", "sub", "jti"})
    void aRefreshTokenWithoutARequiredClaimIsRefused(String claim) {
        Map<String, Object> claims = validRefreshClaims();
        claims.remove(claim);

        assertThatThrownBy(() -> at(T0).validateRefreshToken(refreshSigned("rt+jwt", claims)))
                .isInstanceOf(MalformedJwtException.class);
    }

    @Test
    void anOversizedOrBlankRefreshTokenIsRefusedBeforeParsing() {
        assertThatThrownBy(() -> at(T0).validateRefreshToken("x".repeat(5000)))
                .isInstanceOf(MalformedJwtException.class);
        assertThatThrownBy(() -> at(T0).validateRefreshToken(" ")).isInstanceOf(MalformedJwtException.class);
        assertThatThrownBy(() -> at(T0).validateRefreshToken("garbage")).isInstanceOf(MalformedJwtException.class);
    }

    @Test
    void theRefreshKeyMustDifferFromTheAccessKey() {
        assertThatThrownBy(() -> new JwtService(
                        new JwtProperties(KEY, LIFETIME, "assofin", "assofin-web", null, KEY, null),
                        Clock.fixed(T0, ZoneOffset.UTC)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("refresh-secret-key must differ");
    }

    @Test
    void aWeakRefreshKeyStopsTheStartup() {
        String weak = Base64.getEncoder().encodeToString(new byte[16]);

        assertThatThrownBy(() -> new JwtService(
                        new JwtProperties(KEY, LIFETIME, "assofin", "assofin-web", null, weak, null),
                        Clock.fixed(T0, ZoneOffset.UTC)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("refresh-secret-key must be at least 256 bits");
    }

    @Test
    void theRefreshAudienceMustDifferFromTheAccessAudience() {
        assertThatThrownBy(() ->
                        new JwtProperties(KEY, LIFETIME, "assofin", "assofin-web", null, REFRESH_KEY, "assofin-web"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("refresh-audience must differ");
    }

    /** The claims of a valid refresh token, to change one at a time. */
    private static Map<String, Object> validRefreshClaims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("jti", "token-1");
        claims.put("iss", "assofin");
        claims.put("aud", "assofin-refresh");
        claims.put("sub", "jane@example.org");
        claims.put("sid", "session-1");
        claims.put("version", 1L);
        claims.put("iat", Date.from(T0));
        claims.put("exp", Date.from(SESSION_END));
        return claims;
    }

    /** A token signed with the real refresh key, with any header type and claims. */
    private static String refreshSigned(String type, Map<String, Object> claims) {
        var builder = Jwts.builder();
        if (type != null) {
            builder.header().type(type).and();
        }
        return builder.claims(claims)
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(REFRESH_KEY)), Jwts.SIG.HS256)
                .compact();
    }
}
