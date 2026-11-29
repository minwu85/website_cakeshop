package com.cakeshop.exception;

/** A user-facing error (bad input, wrong password...). The message is shown on the page. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
