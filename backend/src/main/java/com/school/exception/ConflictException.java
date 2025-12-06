package com.school.exception;

/**
 * Exception thrown for conflicts (409)
 */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
