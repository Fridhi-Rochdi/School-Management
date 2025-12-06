package com.school.exception;

/**
 * Exception thrown for internal server errors (500)
 */
public class InternalServerException extends RuntimeException {
    public InternalServerException(String message) {
        super(message);
    }
}
