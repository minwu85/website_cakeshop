package com.cakeshop.interceptor;

import com.cakeshop.entity.Admin;
import com.cakeshop.mapper.AdminMapper;
import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Lets only signed-in, still-active administrators through. A customer session is NOT enough.
 * On every request the admin is re-read from the database, so disabling an admin or changing a role takes
 * effect immediately instead of when the session ends.
 */
public class AdminAuthInterceptor implements HandlerInterceptor {

    private final AdminMapper adminMapper;

    public AdminAuthInterceptor(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        Object stored = session == null ? null : session.getAttribute(SessionKeys.LOGIN_ADMIN);
        if (stored instanceof Admin) {
            Admin fresh = adminMapper.selectById(((Admin) stored).getAdminId());
            if (fresh != null && fresh.getStatus() != null && fresh.getStatus() == 1) {
                fresh.setAdminPwd(null); // never keep the hash in the session
                session.setAttribute(SessionKeys.LOGIN_ADMIN, fresh);
                return true;
            }
            session.removeAttribute(SessionKeys.LOGIN_ADMIN); // disabled or deleted meanwhile
        }
        response.sendRedirect(request.getContextPath() + "/admin/login");
        return false;
    }
}
