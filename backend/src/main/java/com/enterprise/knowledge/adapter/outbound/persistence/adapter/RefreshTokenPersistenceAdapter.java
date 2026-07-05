// adapter/outbound/persistence/adapter/RefreshTokenPersistenceAdapter.java
package com.enterprise.knowledge.adapter.outbound.persistence.adapter;

import com.enterprise.knowledge.adapter.outbound.persistence.entity.RefreshTokenEntity;
import com.enterprise.knowledge.adapter.outbound.persistence.jpa.RefreshTokenJpaRepository;
import com.enterprise.knowledge.domain.model.user.RefreshToken;
import com.enterprise.knowledge.domain.port.outbound.persistence.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        RefreshTokenEntity entity = RefreshTokenEntity.builder()
                .token(refreshToken.token())
                .userId(refreshToken.userId())
                .expiresAt(refreshToken.expiresAt())
                .revoked(refreshToken.revoked())
                .ipAddress(refreshToken.ipAddress())
                .userAgent(refreshToken.userAgent())
                .build();

        RefreshTokenEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return jpaRepository.findByToken(token).map(this::toDomain);
    }

    @Override
    public void revokeByToken(String token) {
        jpaRepository.revokeByToken(token);
    }

    @Override
    public void revokeAllForUser(Long userId) {
        jpaRepository.revokeAllForUser(userId);
    }

    private RefreshToken toDomain(RefreshTokenEntity e) {
        return new RefreshToken(e.getId(), e.getToken(), e.getUserId(), e.getExpiresAt(),
                e.isRevoked(), e.getCreatedAt(), e.getIpAddress(), e.getUserAgent());
    }
}