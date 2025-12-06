package com.school.exception;

/**
 * Exception thrown when a resource is not found (404)
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
