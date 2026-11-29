package com.cakeshop.interceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Cross-site request forgery protection (synchronizer token).
 * Every session gets a random token. JSP forms send it back as the hidden field "_csrf".
 * Every POST/PUT/DELETE/PATCH without the right token is refused with 403, so another website
 * cannot make a signed-in customer or admin submit a form without knowing the token.
 */
public class CsrfInterceptor implements HandlerInterceptor {

    public static final String SESSION_KEY = "csrfToken";
    public static final String FIELD = "_csrf";

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(SESSION_KEY);
        if (token == null) {
            token = newToken();
            session.setAttribute(SESSION_KEY, token);
        }
        request.setAttribute(SESSION_KEY, token); // for ${csrfToken} in JSPs

        if (isSafeMethod(request.getMethod())) {
            return true;
        }
        if (matches(token, request.getParameter(FIELD))) {
            return true;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN,
                "Invalid or missing security token. Please go back, reload the page and try again.");
        return false;
    }

    static boolean isSafeMethod(String method) {
        return "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
                || "OPTIONS".equalsIgnoreCase(method) || "TRACE".equalsIgnoreCase(method);
    }

    /** Constant-time comparison. */
    static boolean matches(String expected, String actual) {
        if (expected == null || actual == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    static String newToken() {
        byte[] b = new byte[32];
        RANDOM.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
