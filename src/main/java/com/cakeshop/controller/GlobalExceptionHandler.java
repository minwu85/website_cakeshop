package com.cakeshop.controller;

import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

/**
 * When the database cannot be reached (MySQL stopped, wrong password...) visitors get a short, friendly
 * "service unavailable" page instead of a Java stack trace. The details go to the server log only.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public String databaseProblem(DataAccessException e, HttpServletResponse response) {
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        log.error("Database problem: {} ({})", root.getMessage(), root.getClass().getSimpleName());
        response.setHeader("Retry-After", "30");
        return "error/database";
    }
}
