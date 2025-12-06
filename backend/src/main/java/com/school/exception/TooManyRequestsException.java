package com.school.exception;

/**
 * Exception thrown for too many requests (429)
 */
public class TooManyRequestsException extends RuntimeException {
    public TooManyRequestsException(String message) {
        super(message);
    }
}
