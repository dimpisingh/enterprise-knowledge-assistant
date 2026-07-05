// infrastructure/security/jwt/JwtTokenProvider.java
package com.enterprise.knowledge.infrastructure.security.jwt;

import com.enterprise.knowledge.domain.model.user.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Generates and validates JWT access tokens.
 *
 * <p>Why HS256 (symmetric) rather than RS256 (asymmetric): this is a
 * monolithic service where the same application both issues and validates
 * tokens — there's no separate "resource server" that needs a public key
 * without the signing secret. HS256 is simpler to operate and sufficiently
 * secure as long as the secret stays server-side, which it does here.
 * If we later split into microservices where other services must verify
 * tokens WITHOUT the ability to mint them, RS256 would become necessary.
 *
 * <p>Claims embedded: subject (username), roles, and userId — enough for
 * JwtAuthenticationFilter to build a full Authentication object WITHOUT a
 * database round-trip on every request. This is a deliberate performance
 * trade-off: role changes take effect only on next login/refresh, not
 * instantly — acceptable for this system's threat model.
 */
@Slf4j
@Component
public class JwtTokenProvider {

    private final Key signingKey;
    private final JwtProperties properties;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        this.signingKey = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(properties.accessTokenExpiration());

        List<String> roleNames = user.roles().stream().map(r -> r.name()).toList();

        return Jwts.builder()
                .setSubject(user.username())
                .claim("userId", user.id())
                .claim("uuid", user.uuid())
                .claim("roles", roleNames)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiry))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims validateAndParseClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.debug("JWT expired: {}", e.getMessage());
            throw e;
        } catch (SignatureException e) {
            log.warn("JWT signature validation failed — possible tampering attempt");
            throw e;
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT validation failed: {}", e.getMessage());
            throw e;
        }
    }

    public boolean isValid(String token) {
        try {
            validateAndParseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}