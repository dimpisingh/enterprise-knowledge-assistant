// domain/model/user/RefreshToken.java
package com.enterprise.knowledge.domain.model.user;

import java.time.Instant;

/**
 * Domain representation of a refresh token. The business rules that govern
 * whether a refresh token can be used to mint a new access token (not
 * expired, not revoked) live here — identical logic must never be
 * duplicated between the service layer and persistence layer.
 */
public record RefreshToken(
        Long id,
        String token,
        Long userId,
        Instant expiresAt,
        boolean revoked,
        Instant createdAt,
        String ipAddress,
        String userAgent
) {

    public boolean isValid() {
        return !revoked && Instant.now().isBefore(expiresAt);
    }

    public RefreshToken revoke() {
        return new RefreshToken(id, token, userId, expiresAt, true, createdAt, ipAddress, userAgent);
    }
}
