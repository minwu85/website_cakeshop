package com.cakeshop.exception;

/** A user-facing error (bad input, wrong password...). The message is shown on the page. */
public class BusinessException extends RuntimeException {

    private final boolean lockout;

    public BusinessException(String message) {
        this(message, false);
    }

    /** lockout = true: the sign-in was refused because of too many failures (not a new wrong password). */
    public BusinessException(String message, boolean lockout) {
        super(message);
        this.lockout = lockout;
    }

    public boolean isLockout() {
        return lockout;
    }
}
