package com.cakeshop.filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 2.0.0 security review: browser-side protections that cost nothing.
 * <ul>
 *   <li><b>nosniff</b> - the browser must trust our content types (an upload can never be run as a script).</li>
 *   <li><b>frame-ancestors 'none' / X-Frame-Options</b> - no other site can put ours in a frame (click-jacking).</li>
 *   <li><b>base-uri, form-action, object-src</b> - an injected tag cannot re-point links, post forms elsewhere or load plug-ins.</li>
 *   <li><b>Referrer-Policy, Permissions-Policy</b> - less leaking, no camera/microphone/location.</li>
 *   <li><b>Cache-Control: no-store</b> on every private page (account, cart, orders, admin, sign-in): after signing out, the
 *       Back button cannot show somebody's orders from the browser cache.</li>
 * </ul>
 * The scripts of the pages are inline (language switch, confirm dialogs), so no script-src rule is set here; that would be
 * the next hardening step (move them into app.js, then add a nonce).
 */
public class SecurityHeadersFilter implements Filter {

    static final String CSP = "frame-ancestors 'none'; base-uri 'self'; form-action 'self'; object-src 'none'";
    private static final String[] PRIVATE = {"/account", "/cart", "/order", "/comment", "/admin", "/login", "/register", "/logout"};

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        if (req instanceof HttpServletRequest && res instanceof HttpServletResponse) {
            HttpServletRequest request = (HttpServletRequest) req;
            HttpServletResponse response = (HttpServletResponse) res;
            response.setHeader("X-Content-Type-Options", "nosniff");
            response.setHeader("X-Frame-Options", "DENY");
            response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
            response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
            response.setHeader("Content-Security-Policy", CSP);
            if (isPrivate(request.getServletPath())) {
                response.setHeader("Cache-Control", "no-store");
                response.setHeader("Pragma", "no-cache");
            }
        }
        chain.doFilter(req, res);
    }

    /** True for the customer and admin areas and the sign-in pages (matched on whole path segments). */
    static boolean isPrivate(String path) {
        if (path == null) {
            return false;
        }
        for (String p : PRIVATE) {
            if (path.equals(p) || path.startsWith(p + "/")) {
                return true;
            }
        }
        return false;
    }
}
