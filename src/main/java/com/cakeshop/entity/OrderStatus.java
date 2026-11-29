package com.cakeshop.entity;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Order states and the transitions an admin may make (see the state diagram in docs/PLAN). */
public final class OrderStatus {
    public static final String PENDING = "PENDING";
    public static final String ACCEPTED = "ACCEPTED";
    public static final String PREPARING = "PREPARING";
    public static final String READY = "READY";
    public static final String COMPLETED = "COMPLETED";
    public static final String REJECTED = "REJECTED";
    public static final String CANCELLED = "CANCELLED";

    public static final List<String> ALL =
            Arrays.asList(PENDING, ACCEPTED, PREPARING, READY, COMPLETED, REJECTED, CANCELLED);

    private static final Map<String, Set<String>> ADMIN_NEXT = new HashMap<>();
    static {
        ADMIN_NEXT.put(PENDING, set(ACCEPTED, REJECTED));
        ADMIN_NEXT.put(ACCEPTED, set(PREPARING));
        ADMIN_NEXT.put(PREPARING, set(READY));
        ADMIN_NEXT.put(READY, set(COMPLETED));
    }

    private OrderStatus() { }

    private static Set<String> set(String... v) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(v)));
    }

    public static boolean adminMayMove(String from, String to) {
        Set<String> next = ADMIN_NEXT.get(from);
        return next != null && next.contains(to);
    }

    public static Set<String> adminNext(String from) {
        Set<String> next = ADMIN_NEXT.get(from);
        return next == null ? Collections.<String>emptySet() : next;
    }

    /** States in which the stock taken by the order has been given back. */
    public static boolean releasesStock(String status) {
        return REJECTED.equals(status) || CANCELLED.equals(status);
    }
}
