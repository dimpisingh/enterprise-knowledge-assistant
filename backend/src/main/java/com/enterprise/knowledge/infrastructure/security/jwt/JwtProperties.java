// infrastructure/security/jwt/JwtProperties.java
package com.enterprise.knowledge.infrastructure.security.jwt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Binds to `app.security.jwt.*` in application.yml, already defined in
 * Sprint 1. @Validated ensures the app fails fast at startup if
 * misconfigured (e.g. missing secret) rather than failing on the first
 * login attempt in production.
 */
@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(

        @NotBlank
        String secret,

        @Positive
        long accessTokenExpiration,

        @Positive
        long refreshTokenExpiration,

        @NotBlank
        String tokenPrefix,

        @NotBlank
        String headerName
) {}