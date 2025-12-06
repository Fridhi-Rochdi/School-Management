package com.school.exception;

/**
 * Exception thrown for unauthorized access (401)
 */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
