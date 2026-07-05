// infrastructure/exception/ErrorResponse.java
package com.enterprise.knowledge.infrastructure.exception;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
        boolean success,
        String errorCode,
        String message,
        List<String> details,
        Instant timestamp,
        String path
) {
    public static ErrorResponse of(String errorCode, String message, String path) {
        return new ErrorResponse(false, errorCode, message, List.of(), Instant.now(), path);
    }

    public static ErrorResponse of(String errorCode, String message, List<String> details, String path) {
        return new ErrorResponse(false, errorCode, message, details, Instant.now(), path);
    }
}