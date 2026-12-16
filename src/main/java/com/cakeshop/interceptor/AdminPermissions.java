package com.cakeshop.interceptor;

import com.cakeshop.entity.Admin;
import java.util.Arrays;
import java.util.List;

/**
 * The permission table of the admin area (1.5.0). One place, pure logic, easy to test.
 * <pre>
 *   SUPER    everything
 *   MANAGER  everything except /admin/admins (staff accounts) and /admin/audit (audit log)
 *   STAFF    only the daily work: dashboard, orders, custom cake requests, own password and profile
 * </pre>
 * The old role NORMAL (before 1.5.0) counts as MANAGER, so nobody loses access when upgrading.
 */
public final class AdminPermissions {

    private static final List<String> STAFF_AREAS = Arrays.asList(
            "/admin/dashboard", "/admin/orders", "/admin/custom", "/admin/messages", "/admin/password", "/admin/profile",
            "/admin/logout", "/admin/login");
    private static final List<String> SUPER_ONLY_AREAS = Arrays.asList("/admin/admins", "/admin/audit");

    private AdminPermissions() {
    }

    /** @param path the path inside the application, already cleaned (no context path, no ;jsessionid, no //). */
    public static boolean allowed(Admin admin, String path) {
        if (admin == null || path == null) {
            return false;
        }
        for (String segment : path.split("/")) {
            if (".".equals(segment) || "..".equals(segment)) {
                return false; // Tomcat already removes these; the table does not depend on that
            }
        }
        if (admin.isSuper()) {
            return true;
        }
        if (matches(SUPER_ONLY_AREAS, path)) {
            return false;
        }
        if (admin.isManagerUp()) {
            return true;
        }
        if ("/admin".equals(path) || "/admin/".equals(path)) {
            return true;
        }
        return Admin.ROLE_STAFF.equals(admin.getRole()) && matches(STAFF_AREAS, path); // unknown roles get nothing
    }

    private static boolean matches(List<String> areas, String path) {
        for (String a : areas) {
            if (path.equals(a) || path.startsWith(a + "/")) {
                return true;
            }
        }
        return false;
    }
}
