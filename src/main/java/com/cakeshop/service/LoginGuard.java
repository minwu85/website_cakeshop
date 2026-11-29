package com.cakeshop.service;

import com.cakeshop.exception.BusinessException;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import org.springframework.stereotype.Component;

/**
 * Slows down password guessing: after MAX_FAILURES wrong passwords for the same name from the same
 * address, further tries are refused for LOCK_MINUTES. State is kept in memory (cleared on restart,
 * not shared between servers) - good enough for one Tomcat; use a database or Redis if you scale out.
 */
@Component
public class LoginGuard {

    static final int MAX_FAILURES = 5;
    static final long LOCK_MILLIS = 15L * 60 * 1000;

    private static final class Entry {
        int failures;
        long lockedUntil;
        long lastFailure;
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final LongSupplier clock;

    public LoginGuard() {
        this(System::currentTimeMillis);
    }

    LoginGuard(LongSupplier clock) { // tests pass a fake clock
        this.clock = clock;
    }

    /** Key = "scope|name|address"; scope separates customer ("u") and admin ("a") sign-ins. */
    public static String key(String scope, String name, String address) {
        return scope + "|" + (name == null ? "" : name.trim().toLowerCase()) + "|" + address;
    }

    /** Throws BusinessException while the key is locked. Call BEFORE checking the password. */
    public void check(String key) {
        Entry e = entries.get(key);
        long now = clock.getAsLong();
        if (e != null && e.lockedUntil > now) {
            long minutes = (e.lockedUntil - now + 59_999) / 60_000;
            throw new BusinessException("Too many failed attempts. Please try again in " + minutes + " minute(s).", true);
        }
    }

    public void recordFailure(String key) {
        long now = clock.getAsLong();
        purgeOld(now);
        Entry e = entries.computeIfAbsent(key, k -> new Entry());
        synchronized (e) {
            if (e.lockedUntil != 0 && e.lockedUntil <= now) { // lock expired: start counting again
                e.failures = 0;
                e.lockedUntil = 0;
            }
            e.failures++;
            e.lastFailure = now;
            if (e.failures >= MAX_FAILURES) {
                e.lockedUntil = now + LOCK_MILLIS;
            }
        }
    }

    public void recordSuccess(String key) {
        entries.remove(key);
    }

    /** Forget old entries so the map cannot grow forever. */
    private void purgeOld(long now) {
        if (entries.size() < 1000) {
            return;
        }
        for (Iterator<Map.Entry<String, Entry>> it = entries.entrySet().iterator(); it.hasNext(); ) {
            Entry e = it.next().getValue();
            if (now - e.lastFailure > LOCK_MILLIS && e.lockedUntil <= now) {
                it.remove();
            }
        }
    }
}
