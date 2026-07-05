// application/service/user/AuthenticationService.java
package com.enterprise.knowledge.application.service.user;

import com.enterprise.knowledge.domain.model.user.RefreshToken;
import com.enterprise.knowledge.domain.model.user.User;
import com.enterprise.knowledge.domain.port.inbound.user.AuthenticateUserUseCase;
import com.enterprise.knowledge.domain.port.inbound.user.LogoutUseCase;
import com.enterprise.knowledge.domain.port.inbound.user.RefreshTokenUseCase;
import com.enterprise.knowledge.domain.port.outbound.persistence.RefreshTokenRepository;
import com.enterprise.knowledge.domain.port.outbound.persistence.UserRepository;
import com.enterprise.knowledge.infrastructure.exception.BusinessException;
import com.enterprise.knowledge.infrastructure.security.jwt.JwtProperties;
import com.enterprise.knowledge.infrastructure.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.java.com.enterprise.knowledge.domain.port.inbound.user.AuthenticateUserUseCase.AuthResult;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Orchestrates the full authentication lifecycle: login, refresh, logout.
 *
 * <p>Design decision — why one class for three use cases: login, refresh,
 * and logout share the same collaborators (UserRepository,
 * RefreshTokenRepository, JwtTokenProvider) and the same conceptual
 * responsibility ("manage a user's authenticated session"). Splitting them
 * into three classes would mean either duplicating constructor
 * dependencies three times or introducing a shared abstract base — neither
 * improves testability or clarity here. Single Responsibility is about one
 * *reason to change*, not one method per class; this class changes only
 * when the token/session lifecycle changes.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService implements AuthenticateUserUseCase, RefreshTokenUseCase, LogoutUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional
    public AuthResult authenticate(String usernameOrEmail, String rawPassword, String ipAddress, String userAgent) {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail)
                .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS", "Invalid username or password"));

        if (user.locked()) {
            log.warn("Login attempt on locked account: {}", user.username());
            throw new BusinessException("ACCOUNT_LOCKED", "Account is locked due to too many failed attempts");
        }

        if (!user.active()) {
            throw new BusinessException("ACCOUNT_INACTIVE", "Account is not active");
        }

        if (!passwordEncoder.matches(rawPassword, user.passwordHash())) {
            User afterFailure = user.withFailedAttempt();
            userRepository.save(afterFailure);
            log.warn("Failed login attempt {} of {} for user: {}",
                    afterFailure.failedAttempts(), 5, user.username());
            throw new BusinessException("INVALID_CREDENTIALS", "Invalid username or password");
        }

        if (!user.canAuthenticate()) {
            throw new BusinessException("ACCOUNT_NOT_AUTHORIZED", "Account has no assigned roles");
        }

        User authenticated = user.withSuccessfulLogin();
        userRepository.save(authenticated);

        return issueTokenPair(authenticated, ipAddress, userAgent);
    }

    @Override
    @Transactional
    public AuthResult refresh(String rawRefreshToken, String ipAddress, String userAgent) {
        RefreshToken existing = refreshTokenRepository.findByToken(rawRefreshToken)
                .orElseThrow(() -> new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token not found"));

        if (!existing.isValid()) {
            log.warn("Attempted reuse of invalid/expired/revoked refresh token for userId={}", existing.userId());
            throw new BusinessException("INVALID_REFRESH_TOKEN", "Refresh token is expired or revoked");
        }

        User user = userRepository.findById(existing.userId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User associated with refresh token no longer exists"));

        if (!user.canAuthenticate()) {
            throw new BusinessException("ACCOUNT_NOT_AUTHORIZED", "Account is no longer eligible to authenticate");
        }

        refreshTokenRepository.revokeByToken(rawRefreshToken);

        return issueTokenPair(user, ipAddress, userAgent);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenRepository.revokeByToken(refreshToken);
    }

    private AuthResult issueTokenPair(User user, String ipAddress, String userAgent) {
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String rawRefreshToken = UUID.randomUUID().toString();

        RefreshToken refreshToken = new RefreshToken(
                null,
                rawRefreshToken,
                user.id(),
                Instant.now().plusMillis(jwtProperties.refreshTokenExpiration()),
                false,
                Instant.now(),
                ipAddress,
                userAgent
        );
        refreshTokenRepository.save(refreshToken);

        return new AuthResult(user, accessToken, rawRefreshToken, jwtProperties.accessTokenExpiration());
    }

    private User loadUserOrThrow(Long userId) {
        throw new BusinessException("USER_NOT_FOUND", "User associated with refresh token no longer exists");
    }
}