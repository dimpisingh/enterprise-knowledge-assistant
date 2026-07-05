// domain/port/inbound/user/RefreshTokenUseCase.java
package com.enterprise.knowledge.domain.port.inbound.user;

/**
 * Use case: exchange a valid refresh token for a new access/refresh token pair.
 *
 * <p>Implements refresh token ROTATION: the old refresh token is revoked as
 * part of this operation and a brand-new one is issued. This means a refresh
 * token is single-use — if an attacker intercepts and replays an already-used
 * refresh token, it will be rejected because it was revoked on first use.
 */
public interface RefreshTokenUseCase {

    AuthenticateUserUseCase.AuthResult refresh(String refreshToken, String ipAddress, String userAgent);
}