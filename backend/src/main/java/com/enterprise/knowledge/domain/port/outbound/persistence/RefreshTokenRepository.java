// domain/port/outbound/persistence/RefreshTokenRepository.java
package com.enterprise.knowledge.domain.port.outbound.persistence;

import com.enterprise.knowledge.domain.model.user.RefreshToken;

import java.util.Optional;

/**
 * Outbound port for refresh token persistence and revocation.
 *
 * <p>Added in Sprint 2 — Sprint 1's Flyway migration (V1) already created
 * the `refresh_tokens` table in anticipation of this, so no schema change
 * is needed here, only the port + adapter.
 */
public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByToken(String token);

    void revokeByToken(String token);

    void revokeAllForUser(Long userId);
}