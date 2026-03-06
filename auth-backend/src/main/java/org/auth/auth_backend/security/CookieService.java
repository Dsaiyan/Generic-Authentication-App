package org.auth.auth_backend.security;


import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@Getter
public class CookieService {

    private final String refreshTokenCookieName;
    private final boolean cookieHttpOnly;
    private final boolean cookieSecure;
    private final String cookieSameSite;
    private final String cookieDomain;
    private final int refreshTokenCookieMaxAge;

    public CookieService(
            @Value("${security.jwt.refresh-token-cookie-name}") String refreshTokenCookieName,
            @Value("${security.jwt.cookie-http-only}") boolean cookieHttpOnly,
            @Value("${security.jwt.cookie-secure}") boolean cookieSecure,
            @Value("${security.jwt.cookie-same-site}") String cookieSameSite,
            @Value("${security.jwt.cookieDomain}") String cookieDomain,
            @Value("${security.jwt.refresh-ttl-seconds}") int refreshTokenCookieMaxAge) {

        this.refreshTokenCookieName = refreshTokenCookieName;
        this.cookieHttpOnly = cookieHttpOnly;
        this.cookieSecure = cookieSecure;
        this.cookieSameSite = cookieSameSite;
        this.cookieDomain = cookieDomain;
        this.refreshTokenCookieMaxAge = refreshTokenCookieMaxAge;
    }
    //    To get the HttpServletResponse we can use Spring's RequestContextHolder.
    //    This utility allows you to retrieve the current request context from any
    //    thread-bound operation without passing the response object through every method.
    //    Implementation Steps :
    //    Modify your CookieService
    //    Update your attachRefreshTokenCookie method (and others) to fetch the response automatically
    //    if it's not provided.

    // method to attached cookie to response
    public void attachRefreshTokenCookie(String refreshToken) {
        // Retrieve response from the current thread context
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if( attributes != null) {
            HttpServletResponse response = attributes.getResponse();
            if ( response != null){
                var responseCookieBuilder = ResponseCookie.from(refreshTokenCookieName, refreshToken)
                        .httpOnly(cookieHttpOnly)
                        .secure(cookieSecure)
                        .sameSite(cookieSameSite)
                        .maxAge(refreshTokenCookieMaxAge)
                        .path("/");
                if (cookieDomain != null && !cookieDomain.isEmpty()) {
                    responseCookieBuilder.domain(cookieDomain);
                }

                ResponseCookie cookie = responseCookieBuilder.build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            }
        }
    }

    //clear the refresh cookie
    public void clearRefreshTokenCookie() {
        // Retrieve response from the current thread context
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if( attributes != null) {
            HttpServletResponse response = attributes.getResponse();
            if ( response != null){
                var responseCookieBuilder = ResponseCookie.from(refreshTokenCookieName, "")
                        .httpOnly(cookieHttpOnly)
                        .secure(cookieSecure)
                        .sameSite(cookieSameSite)
                        .maxAge(0)
                        .path("/");
                if (cookieDomain != null && !cookieDomain.isEmpty()) {
                    responseCookieBuilder.domain(cookieDomain);
                }

                ResponseCookie cookie = responseCookieBuilder.build();
                response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            }
        }
    }

    // add no store header to response
    public void addNoStoreHeader() {
        // Retrieve response from the current thread context
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if( attributes != null) {
            HttpServletResponse response = attributes.getResponse();
            if (response != null) {
                response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
                response.setHeader("Pragma", "no-cache");
            }
        }
    }

    // method to get refresh token from cookies
    public String getRefreshTokenFromCookies() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (refreshTokenCookieName.equals(cookie.getName())) {
                        return cookie.getValue();
                    }
                }
            }
        }
        return null;
    }
}
