package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.cakeshop.exception.BusinessException;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Before;
import org.junit.Test;

public class LoginGuardTest {

    private AtomicLong now;
    private LoginGuard guard;
    private final String key = LoginGuard.key("u", "Alice", "1.2.3.4");

    @Before
    public void setUp() {
        now = new AtomicLong(1_000_000L);
        guard = new LoginGuard(now::get);
    }

    private void failTimes(String k, int n) {
        for (int i = 0; i < n; i++) {
            guard.check(k);
            guard.recordFailure(k);
        }
    }

    private void assertLocked(String k) {
        try {
            guard.check(k);
            fail("expected a lockout");
        } catch (BusinessException e) {
            assertTrue(e.isLockout());
        }
    }

    @Test
    public void lockedAfterFiveFailures() {
        failTimes(key, LoginGuard.MAX_FAILURES - 1);
        guard.check(key); // 4 failures: still allowed
        guard.recordFailure(key);
        assertLocked(key);
    }

    @Test
    public void lockExpiresAfterFifteenMinutesAndCountingStartsAgain() {
        failTimes(key, LoginGuard.MAX_FAILURES);
        assertLocked(key);
        now.addAndGet(LoginGuard.LOCK_MILLIS + 1);
        guard.check(key);                       // allowed again
        guard.recordFailure(key);
        guard.check(key);                       // only 1 failure now, not locked
    }

    @Test
    public void successClearsTheCounter() {
        failTimes(key, LoginGuard.MAX_FAILURES - 1);
        guard.recordSuccess(key);
        failTimes(key, LoginGuard.MAX_FAILURES - 1);
        guard.check(key);
    }

    @Test
    public void keysAreIndependentAndCaseInsensitive() {
        failTimes(key, LoginGuard.MAX_FAILURES);
        assertLocked(LoginGuard.key("u", "ALICE", "1.2.3.4")); // same person, different case
        guard.check(LoginGuard.key("u", "alice", "9.9.9.9"));   // other address
        guard.check(LoginGuard.key("a", "alice", "1.2.3.4"));   // admin sign-in is separate
    }

    @Test
    public void messageSaysHowLongToWait() {
        failTimes(key, LoginGuard.MAX_FAILURES);
        try {
            guard.check(key);
            fail("expected a lockout");
        } catch (BusinessException e) {
            assertTrue(e.getMessage().contains("15"));
            assertEquals(true, e.isLockout());
        }
    }
}
