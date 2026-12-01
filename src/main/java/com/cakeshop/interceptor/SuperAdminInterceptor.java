package com.cakeshop.interceptor;

import com.cakeshop.entity.Admin;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Runs after AdminAuthInterceptor (which has just refreshed the session admin from the database):
 * only SUPER admins may open /admin/admins/**. AdminService checks again before changing anything.
 */
public class SuperAdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        Object stored = session == null ? null : session.getAttribute(SessionKeys.LOGIN_ADMIN);
        if (stored instanceof Admin && ((Admin) stored).isSuper()) {
            return true;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Super Admin rights are required.");
        return false;
    }
}
