// application/dto/response/AuthResponse.java
package com.enterprise.knowledge.application.dto.response;

import java.util.List;

/**
 * Response returned after successful login/refresh.
 *
 * <p>`expiresIn` is in seconds (not ms) — this follows OAuth2's
 * `expires_in` convention, which frontend JWT libraries and interceptors
 * commonly expect, easing future interoperability with standard OAuth2
 * client tooling.
 */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserSummary user
) {
    public record UserSummary(
            String uuid,
            String username,
            String email,
            String firstName,
            String lastName,
            List<String> roles
    ) {}
}