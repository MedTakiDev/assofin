package com.association.assofin.shared.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Issues and checks the access token (SEC-09) and, since AUTH-02, the refresh token.
 *
 * <p>The token says only <b>who</b> ({@code sub}: the email) and <b>until when</b>, plus who issued it
 * for whom ({@code iss}, {@code aud}) and a unique id ({@code jti}, for revocation in AUTH-01). It
 * carries no authorities and no personal data: a JWT is signed, not encrypted, so anyone holding it
 * can read it. Authorities are reloaded from the database on every request (PER-03, BUG-04), so a
 * disabled user or a changed role applies at once.
 *
 * <p>The key is decoded and checked once, when the bean is created: a key that isn't Base64, or is
 * shorter than 256 bits, stops the application at startup instead of failing at the first login.
 *
 * <p><b>Two profiles, never mixed.</b> The refresh token has its own key, its own audience, the
 * header {@code typ: rt+jwt} and no clock skew. Each kind is read only with its own parser, chosen by
 * the caller (the JWT filter or the refresh flow), never by anything inside the token. A refresh token
 * therefore fails the access check on its signature, and the other way round.
 */
@Service
public class JwtService {

    /** HS256 needs a key of at least 256 bits (RFC 7518, section 3.2). */
    static final int MIN_KEY_BYTES = 32;

    /** Header {@code typ} of a refresh token (RFC 8725, section 3.11: explicit typing). */
    public static final String REFRESH_TOKEN_TYPE = "rt+jwt";

    static final String SESSION_ID_CLAIM = "sid";
    static final String VERSION_CLAIM = "version";

    /** A refresh token is about 400 characters; anything far bigger is refused before parsing. */
    static final int MAX_REFRESH_TOKEN_LENGTH = 4096;

    private final JwtProperties properties;
    private final Clock clock;
    private final SecretKey key;
    private final JwtParser parser;
    private final SecretKey refreshKey;
    private final JwtParser refreshParser;

    public JwtService(JwtProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        byte[] accessBytes = keyBytes("secret-key", properties.secretKey());
        byte[] refreshBytes = keyBytes("refresh-secret-key", properties.refreshSecretKey());
        if (MessageDigest.isEqual(accessBytes, refreshBytes)) {
            throw new IllegalStateException("application.security.jwt.refresh-secret-key must differ from secret-key:"
                    + " each token kind needs its own key. Generate one with: openssl rand -base64 32");
        }
        this.key = Keys.hmacShaKeyFor(accessBytes);
        this.refreshKey = Keys.hmacShaKeyFor(refreshBytes);
        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.issuer())
                .requireAudience(properties.audience())
                .clockSkewSeconds(properties.clockSkew().toSeconds())
                .clock(() -> Date.from(clock.instant()))
                .build();
        // No clock skew: the same server signs and checks it, and exp is the session's hard end.
        this.refreshParser = Jwts.parser()
                .verifyWith(refreshKey)
                .requireIssuer(properties.issuer())
                .requireAudience(properties.refreshAudience())
                .clock(() -> Date.from(clock.instant()))
                .build();
    }

    private static byte[] keyBytes(String name, String base64) {
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(base64);
        } catch (DecodingException e) {
            throw new IllegalStateException("application.security.jwt." + name + " is not valid Base64", e);
        }
        if (bytes.length < MIN_KEY_BYTES) {
            throw new IllegalStateException("application.security.jwt." + name + " must be at least 256 bits ("
                    + MIN_KEY_BYTES + " bytes), was " + bytes.length + " bytes. Generate one with: "
                    + "openssl rand -base64 32");
        }
        return bytes;
    }

    public String generateToken(UserDetails user) {
        Instant now = clock.instant();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuer(properties.issuer())
                .audience()
                .add(properties.audience())
                .and()
                .subject(user.getUsername())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(properties.expiration())))
                .signWith(key)
                .compact();
    }

    /**
     * The email in a token whose signature, issuer, audience and expiry are all valid.
     *
     * @throws JwtException if any of them is not (expired, tampered with, another issuer...)
     * @throws IllegalArgumentException if the token is null or blank
     */
    public String extractUsername(String token) {
        return parse(token).getSubject();
    }

    /** True when the token is valid and belongs to {@code user}; throws like {@link #extractUsername}. */
    public boolean isTokenValid(String token, UserDetails user) {
        return user.getUsername().equals(extractUsername(token));
    }

    Claims parse(String token) {
        return parser.parseSignedClaims(token).getPayload();
    }

    // ---------------------------------------------------------------------------------------------
    // Refresh token (AUTH-02)
    // ---------------------------------------------------------------------------------------------

    /** Signs a refresh token: HS256 with the refresh key, {@code typ: rt+jwt}, issued now. */
    public String generateRefreshToken(RefreshTokenClaims claims) {
        return Jwts.builder()
                .header()
                .type(REFRESH_TOKEN_TYPE)
                .and()
                .id(claims.tokenId())
                .issuer(properties.issuer())
                .audience()
                .add(properties.refreshAudience())
                .and()
                .subject(claims.email())
                .claim(SESSION_ID_CLAIM, claims.sessionId())
                .claim(VERSION_CLAIM, claims.version())
                .issuedAt(Date.from(clock.instant()))
                .expiration(Date.from(claims.expiresAt()))
                .signWith(refreshKey, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Checks a refresh token and returns its claims. First the signature (refresh key only, never the
     * access key), issuer, audience and expiry; then, and only then, the header and every claim. Nothing
     * from the token is used before its signature is verified.
     *
     * @throws JwtException when anything is wrong: malformed, oversized, another key or algorithm,
     *     wrong type, expired, missing or invalid claim
     */
    public RefreshTokenClaims validateRefreshToken(String token) {
        if (token == null || token.isBlank() || token.length() > MAX_REFRESH_TOKEN_LENGTH) {
            throw new MalformedJwtException("Refresh token missing or too long");
        }
        Jws<Claims> jws;
        try {
            jws = refreshParser.parseSignedClaims(token);
        } catch (IllegalArgumentException e) {
            throw new MalformedJwtException("Unreadable refresh token", e);
        }
        if (!"HS256".equals(jws.getHeader().getAlgorithm())) {
            throw new UnsupportedJwtException("Refresh tokens are HS256 only");
        }
        if (!REFRESH_TOKEN_TYPE.equals(jws.getHeader().getType())) {
            throw new UnsupportedJwtException("Not a refresh token (typ)");
        }
        Claims claims = jws.getPayload();
        if (!(claims.get(VERSION_CLAIM) instanceof Number number)
                || !(number instanceof Integer || number instanceof Long)) {
            throw new MalformedJwtException("Refresh token without an integer version");
        }
        String email = claims.getSubject();
        String sessionId = claims.get(SESSION_ID_CLAIM, String.class);
        String tokenId = claims.getId();
        Date expiration = claims.getExpiration();
        if (isBlank(email) || isBlank(sessionId) || isBlank(tokenId) || expiration == null) {
            throw new MalformedJwtException("Refresh token with a missing claim");
        }
        try {
            return new RefreshTokenClaims(email, sessionId, number.longValue(), tokenId, expiration.toInstant());
        } catch (IllegalArgumentException e) {
            throw new MalformedJwtException("Refresh token with an invalid claim: " + e.getMessage(), e);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
