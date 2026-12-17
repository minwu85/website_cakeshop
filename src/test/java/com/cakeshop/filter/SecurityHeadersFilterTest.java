package com.cakeshop.filter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

public class SecurityHeadersFilterTest {

    private MockHttpServletResponse run(String servletPath) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", servletPath);
        req.setServletPath(servletPath);
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        new SecurityHeadersFilter().doFilter(req, res, chain);
        assertTrue("the request must continue down the chain", chain.getRequest() != null);
        return res;
    }

    @Test
    public void everyPageGetsTheBasicProtections() throws Exception {
        MockHttpServletResponse res = run("/cakes");
        assertEquals("nosniff", res.getHeader("X-Content-Type-Options"));
        assertEquals("DENY", res.getHeader("X-Frame-Options"));
        assertEquals(SecurityHeadersFilter.CSP, res.getHeader("Content-Security-Policy"));
        assertTrue(res.getHeader("Content-Security-Policy").contains("frame-ancestors 'none'"));
        assertTrue(res.getHeader("Content-Security-Policy").contains("form-action 'self'"));
        assertEquals("strict-origin-when-cross-origin", res.getHeader("Referrer-Policy"));
        assertTrue(res.getHeader("Permissions-Policy").contains("camera=()"));
        assertNull("public pages may be cached", res.getHeader("Cache-Control"));
    }

    @Test
    public void privateAreasAreNeverCached() throws Exception {
        for (String p : new String[] {"/account", "/account/points", "/cart", "/order/12", "/admin/orders", "/login", "/register", "/comment/add"}) {
            assertEquals(p, "no-store", run(p).getHeader("Cache-Control"));
        }
    }

    @Test
    public void onlyWholePathSegmentsCountAsPrivate() {
        assertTrue(SecurityHeadersFilter.isPrivate("/admin"));
        assertFalse("a cake called /orders-and-more is public", SecurityHeadersFilter.isPrivate("/ordering"));
        assertFalse(SecurityHeadersFilter.isPrivate("/cakes/3"));
        assertFalse(SecurityHeadersFilter.isPrivate("/css/style.css"));
        assertFalse(SecurityHeadersFilter.isPrivate(null));
    }
}
