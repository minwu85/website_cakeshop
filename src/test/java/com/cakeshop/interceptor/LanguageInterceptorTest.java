package com.cakeshop.interceptor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.cakeshop.config.LanguageCookieResolver;
import javax.servlet.http.Cookie;
import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.DispatcherServlet;

public class LanguageInterceptorTest {

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private final LanguageInterceptor interceptor = new LanguageInterceptor();

    @Before
    public void setUp() {
        request = new MockHttpServletRequest("GET", "/cakes");
        request.setAttribute(DispatcherServlet.LOCALE_RESOLVER_ATTRIBUTE, new LanguageCookieResolver());
        response = new MockHttpServletResponse();
    }

    @Test
    public void chineseIsRememberedInAnHttpOnlyCookie() {
        request.setParameter("lang", "zh");
        assertTrue(interceptor.preHandle(request, response, null));
        Cookie c = response.getCookie("lang");
        assertNotNull(c);
        assertEquals("zh", c.getValue());
        assertTrue(c.isHttpOnly());
    }

    @Test
    public void unknownOrMissingLanguageIsIgnored() {
        request.setParameter("lang", "xx");
        interceptor.preHandle(request, response, null);
        assertNull(response.getCookie("lang"));

        request = new MockHttpServletRequest("GET", "/cakes");
        request.setAttribute(DispatcherServlet.LOCALE_RESOLVER_ATTRIBUTE, new LanguageCookieResolver());
        response = new MockHttpServletResponse();
        interceptor.preHandle(request, response, null);
        assertNull(response.getCookie("lang"));
    }
}
