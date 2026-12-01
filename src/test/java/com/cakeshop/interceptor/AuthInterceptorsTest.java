package com.cakeshop.interceptor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Admin;
import com.cakeshop.entity.User;
import com.cakeshop.mapper.AdminMapper;
import com.cakeshop.mapper.UserMapper;
import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;

/** The three login-protection interceptors, with mocked mappers and mock servlet objects. */
public class AuthInterceptorsTest {

    private UserMapper userMapper;
    private AdminMapper adminMapper;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @Before
    public void setUp() {
        userMapper = mock(UserMapper.class);
        adminMapper = mock(AdminMapper.class);
        request = new MockHttpServletRequest("GET", "/account");
        request.setSession(new MockHttpSession());
        response = new MockHttpServletResponse();
    }

    private User user(int id, int status) {
        User u = new User();
        u.setUserId(id);
        u.setUserName("u" + id);
        u.setStatus(status);
        u.setPassword("hash");
        return u;
    }

    private Admin admin(int id, String role, int status) {
        Admin a = new Admin();
        a.setAdminId(id);
        a.setAdminName("a" + id);
        a.setRole(role);
        a.setStatus(status);
        a.setAdminPwd("hash");
        return a;
    }

    // ---------- customers ----------

    @Test
    public void guestIsSentToLoginAndRememberedForAfterwards() throws Exception {
        MockHttpServletRequest guest = new MockHttpServletRequest("GET", "/account");
        guest.setServletPath("/account");
        assertFalse(new UserAuthInterceptor(userMapper).preHandle(guest, response, null));
        assertEquals("/login", response.getRedirectedUrl());
        assertEquals("/account", guest.getSession().getAttribute(SessionKeys.NEXT_URL));
    }

    @Test
    public void activeCustomerPassesAndSessionIsRefreshedWithoutHash() throws Exception {
        request.getSession().setAttribute(SessionKeys.LOGIN_USER, user(5, 1));
        User fromDb = user(5, 1);
        fromDb.setAddress("New street 1");
        when(userMapper.selectById(5)).thenReturn(fromDb);

        assertTrue(new UserAuthInterceptor(userMapper).preHandle(request, response, null));
        User inSession = (User) request.getSession().getAttribute(SessionKeys.LOGIN_USER);
        assertSame(fromDb, inSession);
        assertEquals("New street 1", inSession.getAddress());
        assertNull(inSession.getPassword());
    }

    @Test
    public void customerDisabledMeanwhileIsSignedOutAtOnce() throws Exception {
        request.getSession().setAttribute(SessionKeys.LOGIN_USER, user(5, 1));
        when(userMapper.selectById(5)).thenReturn(user(5, 0));

        assertFalse(new UserAuthInterceptor(userMapper).preHandle(request, response, null));
        assertNull(request.getSession().getAttribute(SessionKeys.LOGIN_USER));
        assertEquals("/login", response.getRedirectedUrl());
    }

    @Test
    public void deletedCustomerIsSignedOut() throws Exception {
        request.getSession().setAttribute(SessionKeys.LOGIN_USER, user(5, 1));
        when(userMapper.selectById(5)).thenReturn(null);
        assertFalse(new UserAuthInterceptor(userMapper).preHandle(request, response, null));
    }

    // ---------- admins ----------

    @Test
    public void aCustomerSessionDoesNotOpenAdminPages() throws Exception {
        request.getSession().setAttribute(SessionKeys.LOGIN_USER, user(5, 1));
        assertFalse(new AdminAuthInterceptor(adminMapper).preHandle(request, response, null));
        assertEquals("/admin/login", response.getRedirectedUrl());
    }

    @Test
    public void activeAdminPassesAndRoleIsRefreshedFromTheDatabase() throws Exception {
        request.getSession().setAttribute(SessionKeys.LOGIN_ADMIN, admin(1, "SUPER", 1));
        when(adminMapper.selectById(1)).thenReturn(admin(1, "NORMAL", 1)); // demoted meanwhile

        assertTrue(new AdminAuthInterceptor(adminMapper).preHandle(request, response, null));
        Admin inSession = (Admin) request.getSession().getAttribute(SessionKeys.LOGIN_ADMIN);
        assertEquals("NORMAL", inSession.getRole());
        assertNull(inSession.getAdminPwd());
    }

    @Test
    public void adminDisabledMeanwhileIsSignedOutAtOnce() throws Exception {
        request.getSession().setAttribute(SessionKeys.LOGIN_ADMIN, admin(1, "NORMAL", 1));
        when(adminMapper.selectById(1)).thenReturn(admin(1, "NORMAL", 0));

        assertFalse(new AdminAuthInterceptor(adminMapper).preHandle(request, response, null));
        assertNull(request.getSession().getAttribute(SessionKeys.LOGIN_ADMIN));
    }

    // ---------- super admins ----------

    @Test
    public void onlySuperAdminsPassTheSuperInterceptor() throws Exception {
        SuperAdminInterceptor interceptor = new SuperAdminInterceptor();

        request.getSession().setAttribute(SessionKeys.LOGIN_ADMIN, admin(2, "NORMAL", 1));
        assertFalse(interceptor.preHandle(request, response, null));
        assertEquals(403, response.getStatus());

        request.getSession().setAttribute(SessionKeys.LOGIN_ADMIN, admin(1, "SUPER", 1));
        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), null));
    }
}
