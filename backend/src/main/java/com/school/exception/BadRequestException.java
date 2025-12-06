package com.school.exception;

/**
 * Exception thrown for bad requests (400)
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
