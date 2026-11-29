package com.cakeshop.interceptor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

public class CsrfInterceptorTest {

    private CsrfInterceptor interceptor;

    @Before
    public void setUp() {
        interceptor = new CsrfInterceptor();
    }

    @Test
    public void getRequestsPassAndReceiveAToken() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/cakes");
        MockHttpServletResponse res = new MockHttpServletResponse();
        assertTrue(interceptor.preHandle(req, res, null));
        String token = (String) req.getAttribute(CsrfInterceptor.SESSION_KEY);
        assertNotNull(token);
        assertTrue(token.length() >= 40);
        assertEquals(token, req.getSession().getAttribute(CsrfInterceptor.SESSION_KEY));
    }

    @Test
    public void postWithoutTokenIsForbidden() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/cart/add");
        MockHttpServletResponse res = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(req, res, null));
        assertEquals(403, res.getStatus());
    }

    @Test
    public void postWithWrongTokenIsForbidden() throws Exception {
        MockHttpServletRequest first = new MockHttpServletRequest("GET", "/");
        interceptor.preHandle(first, new MockHttpServletResponse(), null);

        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/cart/add");
        req.setSession(first.getSession());
        req.setParameter(CsrfInterceptor.FIELD, "not-the-token");
        MockHttpServletResponse res = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(req, res, null));
        assertEquals(403, res.getStatus());
    }

    @Test
    public void postWithTheSessionTokenPasses() throws Exception {
        MockHttpServletRequest first = new MockHttpServletRequest("GET", "/");
        interceptor.preHandle(first, new MockHttpServletResponse(), null);
        String token = (String) first.getSession().getAttribute(CsrfInterceptor.SESSION_KEY);

        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/cart/add");
        req.setSession(first.getSession());
        req.setParameter(CsrfInterceptor.FIELD, token);
        MockHttpServletResponse res = new MockHttpServletResponse();
        assertTrue(interceptor.preHandle(req, res, null));
        assertEquals(200, res.getStatus());
    }

    @Test
    public void tokenFromAnotherSessionIsRefused() throws Exception {
        MockHttpServletRequest mine = new MockHttpServletRequest("GET", "/");
        interceptor.preHandle(mine, new MockHttpServletResponse(), null);
        MockHttpServletRequest attacker = new MockHttpServletRequest("GET", "/");
        interceptor.preHandle(attacker, new MockHttpServletResponse(), null);
        String attackerToken = (String) attacker.getSession().getAttribute(CsrfInterceptor.SESSION_KEY);

        MockHttpServletRequest post = new MockHttpServletRequest("POST", "/order/submit");
        post.setSession(mine.getSession());
        post.setParameter(CsrfInterceptor.FIELD, attackerToken);
        MockHttpServletResponse res = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(post, res, null));
    }

    @Test
    public void helpers() {
        assertTrue(CsrfInterceptor.isSafeMethod("get"));
        assertFalse(CsrfInterceptor.isSafeMethod("POST"));
        assertFalse(CsrfInterceptor.isSafeMethod("DELETE"));
        assertFalse(CsrfInterceptor.matches(null, "x"));
        assertFalse(CsrfInterceptor.matches("x", null));
        assertTrue(CsrfInterceptor.matches("abc", "abc"));
        assertFalse(CsrfInterceptor.matches("abc", "abd"));
    }
}
