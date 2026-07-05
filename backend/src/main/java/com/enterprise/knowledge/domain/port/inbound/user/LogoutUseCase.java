// domain/port/inbound/user/LogoutUseCase.java
package com.enterprise.knowledge.domain.port.inbound.user;

/**
 * Use case: log out a user by revoking their refresh token.
 *
 * <p>Does not (and cannot) invalidate an already-issued access token — see
 * the architecture notes on stateless JWTs. This is why access tokens are
 * kept short-lived (15 minutes): logout's practical effect is "no new access
 * tokens after this point," with at most one 15-minute window of exposure.
 */
public interface LogoutUseCase {

    void logout(String refreshToken);
}