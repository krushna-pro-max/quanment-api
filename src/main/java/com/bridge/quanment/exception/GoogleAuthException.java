package com.bridge.quanment.exception;

/**
 * Exception thrown for Google authentication failures.
 */
public class GoogleAuthException extends RuntimeException {
    public GoogleAuthException(String message) {
        super(message);
    }
}
