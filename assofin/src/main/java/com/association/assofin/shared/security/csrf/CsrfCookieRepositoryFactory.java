package com.association.assofin.shared.security.csrf;

import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

/**
 * The CSRF token cookie (SEC-07): the double-submit cookie of a single-page app.
 *
 * <ul>
 *   <li><b>Readable by JavaScript</b> (not HttpOnly): Angular copies it into the {@code X-XSRF-TOKEN}
 *       header. That's safe: the value is not a credential, and another site can't read it.
 *   <li><b>{@code Path=/}</b>: a page such as {@code /auth} can only read cookies whose path covers
 *       it. The repository's default, the context path {@code /api/v1}, would hide it from the app.
 *   <li><b>{@code Secure}, {@code SameSite} and domain</b> as the session cookies
 *       ({@link AuthCookieProperties}), so the profiles stay consistent.
 * </ul>
 */
public final class CsrfCookieRepositoryFactory {

    /** Angular's default names (HttpClientXsrfModule), so the front end needs no extra setting. */
    public static final String COOKIE_NAME = "XSRF-TOKEN";

    public static final String HEADER_NAME = "X-XSRF-TOKEN";

    private CsrfCookieRepositoryFactory() {}

    public static CookieCsrfTokenRepository create(AuthCookieProperties sessionCookie) {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieName(COOKIE_NAME);
        repository.setHeaderName(HEADER_NAME);
        repository.setCookiePath("/");
        repository.setCookieCustomizer(cookie -> {
            cookie.secure(sessionCookie.secure()).sameSite(sessionCookie.sameSite());
            if (sessionCookie.domain() != null) {
                cookie.domain(sessionCookie.domain());
            }
        });
        return repository;
    }
}
