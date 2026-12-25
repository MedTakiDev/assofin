package com.association.assofin.shared.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.io.DecodingException;
import io.jsonwebtoken.security.Keys;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

/**
 * Issues and checks the access token (SEC-09).
 *
 * <p>The token says only <b>who</b> ({@code sub}: the email) and <b>until when</b>, plus who issued it
 * for whom ({@code iss}, {@code aud}) and a unique id ({@code jti}, for revocation in AUTH-01). It
 * carries no authorities and no personal data: a JWT is signed, not encrypted, so anyone holding it
 * can read it. Authorities are reloaded from the database on every request (PER-03, BUG-04), so a
 * disabled user or a changed role applies at once.
 *
 * <p>The key is decoded and checked once, when the bean is created: a key that isn't Base64, or is
 * shorter than 256 bits, stops the application at startup instead of failing at the first login.
 */
@Service
public class JwtService {

    /** HS256 needs a key of at least 256 bits (RFC 7518, section 3.2). */
    static final int MIN_KEY_BYTES = 32;

    private final JwtProperties properties;
    private final Clock clock;
    private final SecretKey key;
    private final JwtParser parser;

    public JwtService(JwtProperties properties, Clock clock) {
        this.properties = properties;
        this.clock = clock;
        this.key = signingKey(properties.secretKey());
        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(properties.issuer())
                .requireAudience(properties.audience())
                .clockSkewSeconds(properties.clockSkew().toSeconds())
                .clock(() -> Date.from(clock.instant()))
                .build();
    }

    private static SecretKey signingKey(String base64) {
        byte[] bytes;
        try {
            bytes = Decoders.BASE64.decode(base64);
        } catch (DecodingException e) {
            throw new IllegalStateException("application.security.jwt.secret-key is not valid Base64", e);
        }
        if (bytes.length < MIN_KEY_BYTES) {
            throw new IllegalStateException("application.security.jwt.secret-key must be at least 256 bits ("
                    + MIN_KEY_BYTES + " bytes), was " + bytes.length + " bytes. Generate one with: "
                    + "openssl rand -base64 32");
        }
        return Keys.hmacShaKeyFor(bytes);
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
}
