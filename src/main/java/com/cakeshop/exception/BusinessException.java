package com.cakeshop.exception;

import java.util.Arrays;

/**
 * A user-facing error (bad input, wrong password...). Two kinds:
 * <ul>
 *   <li>plain: {@code new BusinessException("Some English text")} - shown as written (admin screens);</li>
 *   <li>keyed: {@code BusinessException.of("err.login.invalid")} - the text comes from
 *       i18n/messages*.properties in the visitor's language (customer screens).</li>
 * </ul>
 */
public class BusinessException extends RuntimeException {

    private final String code;      // null for plain messages
    private final Object[] args;
    private final boolean lockout;

    /** Plain (English) message. */
    public BusinessException(String message) {
        this(message, false);
    }

    public BusinessException(String message, boolean lockout) {
        super(message);
        this.code = null;
        this.args = new Object[0];
        this.lockout = lockout;
    }

    private BusinessException(String code, Object[] args, boolean lockout) {
        super(code);
        this.code = code;
        this.args = args;
        this.lockout = lockout;
    }

    /** Message looked up by key; {0}, {1}... in the text are filled from args. */
    public static BusinessException of(String code, Object... args) {
        return new BusinessException(code, args, false);
    }

    /** Same as {@link #of}, flagged as "refused because of too many failed sign-ins". */
    public static BusinessException lockout(String code, Object... args) {
        return new BusinessException(code, args, true);
    }

    /** The visitor's-language text for keyed exceptions; the key plus arguments if no bundle is loaded (tests). */
    @Override
    public String getMessage() {
        if (code == null) {
            return super.getMessage();
        }
        String text = MessageHolder.resolve(code, args);
        return text != null ? text : code + (args.length > 0 ? " " + Arrays.toString(args) : "");
    }

    public String getCode() {
        return code;
    }

    public Object[] getArgs() {
        return args.clone();
    }

    /** True when the sign-in was refused because of too many failures (not a new wrong password). */
    public boolean isLockout() {
        return lockout;
    }
}
