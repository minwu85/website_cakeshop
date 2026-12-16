package com.cakeshop.interceptor;

import com.cakeshop.entity.Admin;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.util.UrlPathHelper;

/**
 * Runs after AdminAuthInterceptor (which has just refreshed the admin from the database) and applies the
 * permission table in {@link AdminPermissions}. Replaces the 1.0 rule "only /admin/admins is special".
 */
public class AdminRoleInterceptor implements org.springframework.web.servlet.HandlerInterceptor {

    private final UrlPathHelper paths = new UrlPathHelper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        Object stored = session == null ? null : session.getAttribute(SessionKeys.LOGIN_ADMIN);
        String path = paths.getPathWithinApplication(request); // decoded, without ;jsessionid, duplicate slashes removed
        if (stored instanceof Admin && AdminPermissions.allowed((Admin) stored, path)) {
            return true;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Your role does not allow this page.");
        return false;
    }
}
