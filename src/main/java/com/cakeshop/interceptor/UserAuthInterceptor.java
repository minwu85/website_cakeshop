package com.cakeshop.interceptor;

import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Lets only signed-in customers through; others are sent to /login and returned afterwards. */
public class UserAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SessionKeys.LOGIN_USER) != null) {
            return true;
        }
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            request.getSession(true).setAttribute(SessionKeys.NEXT_URL, SessionKeys.currentPath(request));
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
