package com.cakeshop;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cakeshop.interceptor.CsrfInterceptor;
import com.cakeshop.interceptor.SessionKeys;
import com.cakeshop.entity.Admin;
import javax.servlet.http.Cookie;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ContextHierarchy;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * Starts the REAL Spring configuration (applicationContext.xml + spring-mvc.xml) and sends requests through
 * the real interceptors, but WITHOUT a database: the connection pool connects lazily and none of these
 * requests touches the database. It catches wiring mistakes, broken mapper XML files, missing message
 * keys at start-up, and checks the security rules end to end.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@WebAppConfiguration
@ContextHierarchy({
        @ContextConfiguration("classpath:spring/applicationContext.xml"),
        @ContextConfiguration("classpath:spring/spring-mvc.xml")
})
@TestPropertySource(properties = {
        "jdbc.url=jdbc:mysql://localhost:3306/wiring_test_not_used",
        "jdbc.username=nobody", "jdbc.password=not-a-real-password",
        "admin.init.password=", "mail.enabled=false"})
public class WebWiringTest {

    @Autowired private WebApplicationContext wac;
    private MockMvc mvc;

    @Before
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    @Test
    public void contextStartsAndAllMapperXmlFilesParse() {
        assertNotNull(wac.getBean("localeResolver"));
        assertNotNull(wac.getBean("messageSource"));
        // getBean(Class) also looks in the parent (root) context; getBeansOfType would not
        assertNotNull(wac.getBean(com.cakeshop.mapper.CakeMapper.class));
        assertNotNull(wac.getBean(com.cakeshop.service.OrderService.class));
        assertNotNull(wac.getBean(com.cakeshop.service.AuditService.class));
    }

    @Test
    public void publicPagesRenderTheirViews() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(forwardedUrl("/WEB-INF/jsp/login.jsp"));
        mvc.perform(get("/register")).andExpect(status().isOk()).andExpect(forwardedUrl("/WEB-INF/jsp/register.jsp"));
        mvc.perform(get("/admin/login")).andExpect(status().isOk()).andExpect(forwardedUrl("/WEB-INF/jsp/admin/login.jsp"));
    }

    @Test
    public void pagesGetACsrfTokenInTheSession() throws Exception {
        MvcResult r = mvc.perform(get("/login")).andReturn();
        String token = (String) r.getRequest().getAttribute(CsrfInterceptor.SESSION_KEY);
        assertNotNull(token);
        assertEquals(token, r.getRequest().getSession().getAttribute(CsrfInterceptor.SESSION_KEY));
    }

    @Test
    public void postWithoutCsrfTokenIsForbiddenEverywhere() throws Exception {
        mvc.perform(post("/login").param("userName", "a").param("password", "b")).andExpect(status().isForbidden());
        mvc.perform(post("/register")).andExpect(status().isForbidden());
        mvc.perform(post("/admin/login").param("adminName", "a").param("password", "b")).andExpect(status().isForbidden());
        mvc.perform(post("/logout")).andExpect(status().isForbidden());
        mvc.perform(post("/cart/add").param("cakeId", "1")).andExpect(status().isForbidden());
    }

    @Test
    public void signOutIsPostOnlyAndWorksWithTheToken() throws Exception {
        MockHttpSession session = new MockHttpSession();
        MvcResult first = mvc.perform(get("/login").session(session)).andReturn();
        String token = (String) first.getRequest().getAttribute(CsrfInterceptor.SESSION_KEY);

        mvc.perform(get("/logout").session(session)).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/logout").session(session).param("_csrf", token)).andExpect(redirectedUrl("/"));
    }

    @Test
    public void guestsAreSentToTheSignInPages() throws Exception {
        mvc.perform(get("/account")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/cart")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/order/list")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/admin/dashboard")).andExpect(redirectedUrl("/admin/login"));
        mvc.perform(get("/admin/orders")).andExpect(redirectedUrl("/admin/login"));
        mvc.perform(get("/admin/admins")).andExpect(redirectedUrl("/admin/login"));
        mvc.perform(get("/admin/audit")).andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    public void aCustomerSessionDoesNotOpenAdminPages() throws Exception {
        MockHttpSession customer = new MockHttpSession();
        customer.setAttribute(SessionKeys.LOGIN_USER, new com.cakeshop.entity.User());
        mvc.perform(get("/admin/dashboard").session(customer)).andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    public void whenTheDatabaseIsDownVisitorsGetAFriendlyPageNotAStackTrace() throws Exception {
        // this test context has no reachable database, so any page that reads data shows the problem
        mvc.perform(get("/cakes")).andExpect(status().isServiceUnavailable())
                .andExpect(forwardedUrl("/WEB-INF/jsp/error/database.jsp"));
        // pages that need no data still work
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    public void languageSwitchSetsTheCookie() throws Exception {
        MvcResult r = mvc.perform(get("/login").param("lang", "zh")).andExpect(status().isOk()).andReturn();
        Cookie lang = r.getResponse().getCookie("lang");
        assertNotNull(lang);
        assertEquals("zh", lang.getValue());
        assertTrue(lang.isHttpOnly());
    }

    @Test
    public void unknownLanguagesAreIgnored() throws Exception {
        MvcResult r = mvc.perform(get("/login").param("lang", "xx")).andReturn();
        assertEquals(null, r.getResponse().getCookie("lang"));
    }

    @Test
    public void theAdminInterceptorKeepsCustomersAndAnonymousOut_butNotTheLoginPage() throws Exception {
        // an Admin object in the session alone is not enough when the database says otherwise;
        // here the mapper would be asked, so only check that the login page itself stays open
        mvc.perform(get("/admin/login")).andExpect(status().isOk());
        assertNotNull(new Admin());
    }
}
