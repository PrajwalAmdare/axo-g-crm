package com.axog.crm.exception;

/**
 * Thrown when user is authenticated but not authorized for the action.
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
