// application/dto/response/ApiResponse.java
package com.enterprise.knowledge.application.dto.response;

import java.time.Instant;

/**
 * Generic envelope for successful API responses. Wrapping every response
 * body in a consistent shape (success flag, timestamp, payload) makes
 * frontend error/success handling uniform across every endpoint in the
 * system, not just auth.
 */
public record ApiResponse<T>(
        boolean success,
        T data,
        String message,
        Instant timestamp
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, data, message, Instant.now());
    }
}