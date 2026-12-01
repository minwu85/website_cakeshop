package com.cakeshop.interceptor;

import com.cakeshop.entity.User;
import com.cakeshop.mapper.UserMapper;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Lets only signed-in, still-active customers through; others are sent to /login and returned afterwards.
 * The customer is re-read from the database on every request, so an admin disabling an account ends that
 * customer's open session at once, and profile changes show up without signing in again.
 */
public class UserAuthInterceptor implements HandlerInterceptor {

    private final UserMapper userMapper;

    public UserAuthInterceptor(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        Object stored = session == null ? null : session.getAttribute(SessionKeys.LOGIN_USER);
        if (stored instanceof User) {
            User fresh = userMapper.selectById(((User) stored).getUserId());
            if (fresh != null && fresh.getStatus() != null && fresh.getStatus() == 1) {
                fresh.setPassword(null); // never keep the hash in the session
                session.setAttribute(SessionKeys.LOGIN_USER, fresh);
                return true;
            }
            session.removeAttribute(SessionKeys.LOGIN_USER); // disabled or deleted meanwhile
        }
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            request.getSession(true).setAttribute(SessionKeys.NEXT_URL, SessionKeys.currentPath(request));
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
