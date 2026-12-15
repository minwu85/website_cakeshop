package com.cakeshop.interceptor;

import com.cakeshop.entity.Admin;
import com.cakeshop.service.AuditService;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.support.RequestContextUtils;

/**
 * Records every state-changing request (POST) in the admin area, without touching the controllers.
 * The action comes from the URL ("/admin/orders/12/status" becomes "orders:status", target 12), the outcome
 * from the flash message the controller set ("error" = FAILED), and only whitelisted request values are
 * kept as detail - passwords and free text are never written to the log.
 * Runs after the CSRF and login checks, so rejected requests are not logged.
 */
public class AuditInterceptor implements HandlerInterceptor {

    private static final Pattern PATH = Pattern.compile("^/admin/([a-z]+)(?:/(\\d+))?(?:/([a-z]+))?$");
    private static final Set<String> NO_VERB_ACTIONS = new HashSet<>(Arrays.asList("login", "logout", "password"));
    /** Request values that are safe to keep. Everything else (passwords, remarks, content...) is dropped. */
    static final String[] DETAIL_PARAMS = {"to", "role", "status", "adminName", "typeName", "cakeCode", "category", "name"};

    private final AuditService audit;

    public AuditInterceptor(AuditService audit) {
        this.audit = audit;
    }

    private static final String ACTOR_ATTR = AuditInterceptor.class.getName() + ".actor";

    /** Remembers who is acting BEFORE the controller runs (sign-out removes the admin from the session). */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Admin admin = adminOf(request);
        if (admin != null) {
            request.setAttribute(ACTOR_ATTR, admin);
        }
        return true;
    }

    private static Admin adminOf(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object stored = session == null ? null : session.getAttribute(SessionKeys.LOGIN_ADMIN);
        return stored instanceof Admin ? (Admin) stored : null;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return;
        }
        Matcher m = PATH.matcher(request.getServletPath());
        if (!m.matches()) {
            return;
        }
        String area = m.group(1);
        String id = m.group(2);
        String verb = m.group(3);

        Admin admin = (Admin) request.getAttribute(ACTOR_ATTR);
        if (admin == null) {
            admin = adminOf(request); // sign-in: the admin only exists in the session after the controller ran
        }

        String action = actionOf(area, id, verb);
        String name = admin != null ? admin.getAdminName() : null;
        String outcome;
        if ("login".equals(area)) {
            outcome = admin != null ? "OK" : "FAILED";
            if (admin == null) { // a failed sign-in: keep the name that was tried, it helps to spot guessing
                name = clean(request.getParameter("adminName"), 50);
            }
        } else if (ex != null) {
            outcome = "ERROR";
        } else {
            outcome = isFailed(request) ? "FAILED" : "OK";
        }
        audit.record(admin == null ? null : admin.getAdminId(), name, action, id, detailOf(request), outcome,
                request.getRemoteAddr());
    }

    static String actionOf(String area, String id, String verb) {
        if (NO_VERB_ACTIONS.contains(area) && id == null && verb == null) {
            return area;
        }
        if (verb != null) {
            return area + ":" + verb;
        }
        return area + (id != null ? ":update" : ":create");
    }

    private static boolean isFailed(HttpServletRequest request) {
        FlashMap out = RequestContextUtils.getOutputFlashMap(request);
        return out != null && out.containsKey("error");
    }

    static String detailOf(HttpServletRequest request) {
        Map<String, String> kept = new LinkedHashMap<>();
        for (String key : DETAIL_PARAMS) {
            String v = clean(request.getParameter(key), 40);
            if (v != null && !v.isEmpty()) {
                kept.put(key, v);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : kept.entrySet()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(e.getKey()).append('=').append(e.getValue());
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    /** Trims, cuts to max characters and replaces control characters (no line breaks in a log line). */
    static String clean(String s, int max) {
        if (s == null) {
            return null;
        }
        String t = s.trim().replaceAll("\\p{Cntrl}", " ");
        return t.length() <= max ? t : t.substring(0, max);
    }
}
