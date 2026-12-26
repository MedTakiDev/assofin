package com.association.assofin.shared.security.cookie;

import com.association.assofin.shared.security.jwt.JwtProperties;
import com.association.assofin.shared.security.refresh.IssuedRefreshToken;
import com.association.assofin.shared.security.refresh.RefreshTokenProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseCookie.ResponseCookieBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.util.WebUtils;

/**
 * The only place that knows how the authentication cookies are written and read: the access token
 * (the JWT, sent to every endpoint) and, since AUTH-01, the refresh token (sent to {@code /auth} only).
 * Nothing else in the application should mention their names or attributes.
 */
@Service
@RequiredArgsConstructor
public class AuthCookieService {

    private final AuthCookieProperties properties;
    private final JwtProperties jwtProperties;
    private final RefreshTokenProperties refreshProperties;

    /**
     * Cookie that stores the JWT. It expires together with the token it carries.
     */
    public ResponseCookie createAccessTokenCookie(String jwt) {
        return baseCookie(jwt).maxAge(jwtProperties.expiration()).build();
    }

    /**
     * Cookie that makes the browser delete the authentication cookie immediately.
     */
    public ResponseCookie createClearingCookie() {
        return baseCookie("").maxAge(Duration.ZERO).build();
    }

    /**
     * The JWT sent by the browser, or {@code null} when the request has no authentication cookie.
     */
    public @Nullable String extractAccessToken(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, properties.name());
        return cookie != null ? cookie.getValue() : null;
    }

    /**
     * Cookie that stores the refresh token (AUTH-02). It lives exactly as long as the session has left,
     * {@code maxAge} from {@link IssuedRefreshToken}: each rotation shortens it, and it is never a new
     * full lifetime. The idle limit is enforced by Redis, so the browser needs no earlier expiry.
     */
    public ResponseCookie createRefreshTokenCookie(IssuedRefreshToken refreshToken) {
        return refreshCookie(refreshToken.token()).maxAge(refreshToken.maxAge()).build();
    }

    /**
     * Cookie that makes the browser delete the refresh cookie immediately.
     */
    public ResponseCookie createClearingRefreshCookie() {
        return refreshCookie("").maxAge(Duration.ZERO).build();
    }

    /**
     * The refresh token sent by the browser, or {@code null} when there is none.
     */
    public @Nullable String extractRefreshToken(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, refreshProperties.cookieName());
        return cookie != null ? cookie.getValue() : null;
    }

    /**
     * Same security attributes as the access cookie; only the name and the narrower path differ.
     */
    private ResponseCookieBuilder refreshCookie(String value) {
        return ResponseCookie.from(refreshProperties.cookieName(), value)
                .httpOnly(true)
                .secure(properties.secure())
                .sameSite(properties.sameSite())
                .path(refreshProperties.cookiePath())
                .domain(properties.domain());
    }

    /**
     * Attributes shared by the access cookie and its clearing cookie. A browser identifies a cookie by name, domain and path, so a
     * clearing cookie only works if it matches the original: building both here guarantees that.
     */
    private ResponseCookieBuilder baseCookie(String value) {
        return ResponseCookie.from(properties.name(), value)
                .httpOnly(true) // not readable from JavaScript (XSS cannot steal it)
                .secure(properties.secure()) // only sent over HTTPS
                .sameSite(properties.sameSite()) // not sent on cross-site requests (CSRF mitigation)
                .path(properties.path())
                .domain(properties.domain()); // null = host-only cookie
    }
}
