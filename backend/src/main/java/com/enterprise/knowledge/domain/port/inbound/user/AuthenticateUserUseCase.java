
package com.enterprise.knowledge.domain.port.inbound.user;

import com.enterprise.knowledge.domain.model.user.User;

/**
 * Use case: authenticate a user with credentials and issue tokens.
 *
 * <p>The return type AuthResult is a domain-level result object (not a
 * framework DTO) so this interface has zero knowledge of REST, JSON, or
 * HTTP status codes — it could equally be invoked from a CLI or a gRPC
 * adapter without modification.
 */
public interface AuthenticateUserUseCase {

    AuthResult authenticate(String usernameOrEmail, String rawPassword, String ipAddress, String userAgent);

    /**
     * Domain-level result of a successful authentication.
     * Deliberately distinct from the DTO `AuthResponse` used at the REST
     * boundary — this record belongs to the domain and must not import
     * transport-layer types (see ArchUnit: dtosMustNotBeUsedInDomain).
     */
    record AuthResult(
            User user,
            String accessToken,
            String refreshToken,
            long accessTokenExpiresInMs
    ) {}
}