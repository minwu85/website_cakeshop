package com.cakeshop.interceptor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.cakeshop.entity.Admin;
import com.cakeshop.service.AuditService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.FlashMap;

public class AuditInterceptorTest {

    private AuditService audit;
    private AuditInterceptor interceptor;
    private MockHttpServletResponse response;

    @Before
    public void setUp() {
        audit = mock(AuditService.class);
        interceptor = new AuditInterceptor(audit);
        response = new MockHttpServletResponse();
    }

    private Admin admin() {
        Admin a = new Admin();
        a.setAdminId(1);
        a.setAdminName("boss");
        return a;
    }

    private MockHttpServletRequest post(String path, boolean signedIn) {
        MockHttpServletRequest r = new MockHttpServletRequest("POST", path);
        r.setServletPath(path);
        if (signedIn) {
            r.getSession(true).setAttribute(SessionKeys.LOGIN_ADMIN, admin());
        }
        return r;
    }

    private void run(MockHttpServletRequest r, Exception ex) {
        interceptor.preHandle(r, response, null);
        interceptor.afterCompletion(r, response, null, ex);
    }

    private ArgumentCaptor<String> record(int adminId, String name) {
        ArgumentCaptor<String> action = ArgumentCaptor.forClass(String.class);
        return action;
    }

    @Test
    public void orderStatusChangeIsLoggedWithTargetAndWhitelistedDetail() {
        MockHttpServletRequest r = post("/admin/orders/12/status", true);
        r.setParameter("to", "ACCEPTED");
        r.setParameter("_csrf", "secret-token");
        run(r, null);
        verify(audit).record(eq(1), eq("boss"), eq("orders:status"), eq("12"), eq("to=ACCEPTED"), eq("OK"),
                eq("127.0.0.1"));
    }

    @Test
    public void passwordsAndFreeTextAreNeverLogged() {
        MockHttpServletRequest r = post("/admin/admins/3/password", true);
        r.setParameter("newPassword", "hunter2-hunter2");
        r.setParameter("password", "hunter2");
        r.setParameter("current", "old");
        r.setParameter("remark", "private note");
        run(r, null);
        ArgumentCaptor<String> detail = ArgumentCaptor.forClass(String.class);
        verify(audit).record(eq(1), eq("boss"), eq("admins:password"), eq("3"), detail.capture(), eq("OK"), anyString());
        assertNull(detail.getValue());
    }

    @Test
    public void actionNamesFollowTheUrl() {
        assertEquals("admins:create", AuditInterceptor.actionOf("admins", null, null));
        assertEquals("cakes:update", AuditInterceptor.actionOf("cakes", "5", null));
        assertEquals("cakes:unlist", AuditInterceptor.actionOf("cakes", "5", "unlist"));
        assertEquals("login", AuditInterceptor.actionOf("login", null, null));
        assertEquals("password", AuditInterceptor.actionOf("password", null, null));
    }

    @Test
    public void getRequestsAndOddPathsAreIgnored() {
        MockHttpServletRequest get = new MockHttpServletRequest("GET", "/admin/orders");
        get.setServletPath("/admin/orders");
        run(get, null);
        run(post("/admin/orders/12/status/extra", true), null);
        run(post("/cart/add", true), null);
        verify(audit, never()).record(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    public void errorFlashMeansFailedAndExceptionMeansError() {
        MockHttpServletRequest failed = post("/admin/orders/12/status", true);
        FlashMap flash = new FlashMap();
        flash.put("error", "cannot");
        failed.setAttribute(DispatcherServlet.OUTPUT_FLASH_MAP_ATTRIBUTE, flash);
        run(failed, null);
        verify(audit).record(any(), any(), eq("orders:status"), any(), any(), eq("FAILED"), any());

        run(post("/admin/cakes/5/unlist", true), new IllegalStateException("boom"));
        verify(audit).record(any(), any(), eq("cakes:unlist"), any(), any(), eq("ERROR"), any());
    }

    @Test
    public void failedSignInKeepsTheNameThatWasTried() {
        MockHttpServletRequest r = post("/admin/login", false);
        r.setParameter("adminName", "mallory\nINJECTED");
        r.setParameter("password", "guess");
        run(r, null);
        ArgumentCaptor<String> name = ArgumentCaptor.forClass(String.class);
        verify(audit).record(eq(null), name.capture(), eq("login"), eq(null), any(), eq("FAILED"), any());
        assertFalse("no line breaks in a log line", name.getValue().contains("\n"));
        assertEquals("mallory INJECTED", name.getValue());
    }

    @Test
    public void successfulSignInIsLoggedWithTheNewSession() {
        MockHttpServletRequest r = post("/admin/login", false);
        interceptor.preHandle(r, response, null);
        r.getSession(true).setAttribute(SessionKeys.LOGIN_ADMIN, admin()); // the controller signs the admin in
        interceptor.afterCompletion(r, response, null, null);
        verify(audit).record(eq(1), eq("boss"), eq("login"), eq(null), any(), eq("OK"), any());
    }

    @Test
    public void signOutStillShowsWhoSignedOut() {
        MockHttpServletRequest r = post("/admin/logout", true);
        interceptor.preHandle(r, response, null);
        r.getSession().removeAttribute(SessionKeys.LOGIN_ADMIN); // the controller removes the admin
        interceptor.afterCompletion(r, response, null, null);
        verify(audit).record(eq(1), eq("boss"), eq("logout"), eq(null), any(), eq("OK"), any());
    }
}
