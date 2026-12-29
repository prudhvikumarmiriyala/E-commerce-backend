package com.fakestore.backend.exception;

/**
 * Thrown when a client supplies invalid business parameters (e.g., min > max price).
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
