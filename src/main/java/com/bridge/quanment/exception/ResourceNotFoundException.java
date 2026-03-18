package com.bridge.quanment.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a requested resource cannot be found in the database.
 * {@code @ResponseStatus} maps this exception to HTTP 404 when it propagates
 * past the controller layer; {@link GlobalExceptionHandler} also catches it
 * explicitly to return a structured {@link ErrorResponse} body.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
