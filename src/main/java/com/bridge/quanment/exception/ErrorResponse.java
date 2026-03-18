package com.bridge.quanment.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Uniform error payload returned by {@link GlobalExceptionHandler} for all
 * error responses. Using a dedicated wrapper ensures clients always receive the
 * same JSON structure regardless of the exception type.
 */
@Data
@AllArgsConstructor
public class ErrorResponse {
    private int status;       // HTTP status code (e.g. 404, 400, 500)
    private String error;     // Short error category (e.g. "Not Found")
    private String message;   // Human-readable detail, safe to surface to API consumers
    private LocalDateTime timestamp;
}
