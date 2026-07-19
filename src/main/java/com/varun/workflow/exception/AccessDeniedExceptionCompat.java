package com.varun.workflow.exception;

/** Thrown when a user tries to act on a resource they don't own or have rights to. */
public class AccessDeniedExceptionCompat extends RuntimeException {
    public AccessDeniedExceptionCompat(String message) {
        super(message);
    }
}
