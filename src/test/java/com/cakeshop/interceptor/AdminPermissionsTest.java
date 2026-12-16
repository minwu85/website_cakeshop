package com.cakeshop.interceptor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.cakeshop.entity.Admin;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

public class AdminPermissionsTest {

    private static Admin admin(String role) {
        Admin a = new Admin();
        a.setAdminId(1);
        a.setRole(role);
        a.setStatus(1);
        return a;
    }

    private static final String[] SHOP_PAGES = {"/admin/cakes", "/admin/cakes/5/edit", "/admin/types", "/admin/users",
            "/admin/comments", "/admin/blogs", "/admin/team"};
    private static final String[] DAILY_PAGES = {"/admin/dashboard", "/admin/orders", "/admin/orders/7", "/admin/orders/7/status",
            "/admin/custom", "/admin/custom/3/quote", "/admin/messages", "/admin/messages/4/reply", "/admin/password", "/admin/profile", "/admin/logout"};
    private static final String[] OWNER_PAGES = {"/admin/admins", "/admin/admins/2/edit", "/admin/audit"};

    @Test
    public void superAdminMayOpenEverything() {
        Admin a = admin("SUPER");
        for (String p : concat(SHOP_PAGES, DAILY_PAGES, OWNER_PAGES)) {
            assertTrue(p, AdminPermissions.allowed(a, p));
        }
    }

    @Test
    public void managerHasTheShopButNotStaffAccountsOrAuditLog() {
        for (String role : new String[]{"MANAGER", "NORMAL"}) { // NORMAL = the pre-1.5.0 name
            Admin a = admin(role);
            for (String p : concat(SHOP_PAGES, DAILY_PAGES)) {
                assertTrue(role + " " + p, AdminPermissions.allowed(a, p));
            }
            for (String p : OWNER_PAGES) {
                assertFalse(role + " " + p, AdminPermissions.allowed(a, p));
            }
        }
    }

    @Test
    public void staffGetsOnlyTheDailyWork() {
        Admin a = admin("STAFF");
        for (String p : DAILY_PAGES) {
            assertTrue(p, AdminPermissions.allowed(a, p));
        }
        for (String p : concat(SHOP_PAGES, OWNER_PAGES)) {
            assertFalse(p, AdminPermissions.allowed(a, p));
        }
    }

    @Test
    public void lookAlikePathsAreNotMistakenForAllowedOnes() {
        Admin staff = admin("STAFF");
        assertFalse(AdminPermissions.allowed(staff, "/admin/orders-export"));   // only whole path segments match
        assertFalse(AdminPermissions.allowed(staff, "/admin/ordersx/1"));
        assertFalse(AdminPermissions.allowed(staff, "/admin/customers"));
        assertFalse(AdminPermissions.allowed(staff, "/admin/dashboards"));
        assertTrue(AdminPermissions.allowed(admin("MANAGER"), "/admin/adminsx")); // not the staff-accounts area
        assertFalse(AdminPermissions.allowed(admin("MANAGER"), "/admin/admins"));
    }

    @Test
    public void unknownOrMissingRolesAndPathsGetNothing() {
        assertFalse(AdminPermissions.allowed(admin("ROOT"), "/admin/orders"));
        assertFalse(AdminPermissions.allowed(admin(null), "/admin/orders"));
        assertFalse(AdminPermissions.allowed(null, "/admin/orders"));
        assertFalse(AdminPermissions.allowed(admin("SUPER"), null));
    }

    // ---------- the interceptor around it ----------

    private int run(Admin admin, String uri) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/cakeshop" + uri);
        req.setContextPath("/cakeshop");
        req.setServletPath("");
        if (admin != null) {
            req.getSession().setAttribute(SessionKeys.LOGIN_ADMIN, admin);
        }
        MockHttpServletResponse res = new MockHttpServletResponse();
        boolean ok = new AdminRoleInterceptor().preHandle(req, res, null);
        return ok ? 200 : res.getStatus();
    }

    @Test
    public void interceptorAnswers403ForForbiddenPagesAndPassesAllowedOnes() throws Exception {
        assertEquals(200, run(admin("STAFF"), "/admin/orders/5"));
        assertEquals(403, run(admin("STAFF"), "/admin/cakes"));
        assertEquals(403, run(admin("MANAGER"), "/admin/audit"));
        assertEquals(200, run(admin("SUPER"), "/admin/audit"));
        assertEquals(403, run(null, "/admin/orders")); // no admin in the session at all
    }

    @Test
    public void tricksInTheAddressDoNotBypassTheTable() throws Exception {
        assertEquals(403, run(admin("STAFF"), "/admin//cakes"));            // double slash
        assertEquals(403, run(admin("STAFF"), "/admin/cakes;x=/orders"));    // path parameter
        assertEquals(403, run(admin("STAFF"), "/admin/%63akes"));            // percent-encoded letter
        assertEquals(403, run(admin("STAFF"), "/admin/orders/../cakes"));    // dot segments
    }

    private static String[] concat(String[]... parts) {
        java.util.List<String> all = new java.util.ArrayList<>();
        for (String[] p : parts) {
            all.addAll(java.util.Arrays.asList(p));
        }
        return all.toArray(new String[0]);
    }
}
