package com.cakeshop.interceptor;

import javax.servlet.http.HttpServletRequest;

public final class SessionKeys {
    public static final String LOGIN_USER = "loginUser";
    public static final String LOGIN_ADMIN = "loginAdmin";
    public static final String NEXT_URL = "nextUrl";

    private SessionKeys() { }

    /** Path (+ query) of the current request, without the context path. Always starts with a single "/". */
    static String currentPath(HttpServletRequest request) {
        String path = request.getServletPath();
        String query = request.getQueryString();
        return query == null ? path : path + "?" + query;
    }

    /** Only same-site relative paths are allowed as a post-login target (prevents open redirects). */
    public static boolean isSafeLocalPath(String path) {
        return path != null && path.startsWith("/") && !path.startsWith("//")
                && !path.contains("\\") && !path.contains("\r") && !path.contains("\n");
    }
}
