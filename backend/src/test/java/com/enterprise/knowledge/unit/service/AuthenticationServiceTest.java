// src/test/java/com/enterprise/knowledge/unit/service/AuthenticationServiceTest.java
package com.enterprise.knowledge.unit.service;

import com.enterprise.knowledge.application.service.user.AuthenticationService;
import com.enterprise.knowledge.domain.model.user.RefreshToken;
import com.enterprise.knowledge.domain.model.user.Role;
import com.enterprise.knowledge.domain.model.user.User;
import com.enterprise.knowledge.domain.port.inbound.user.AuthenticateUserUseCase;
import com.enterprise.knowledge.domain.port.outbound.persistence.RefreshTokenRepository;
import com.enterprise.knowledge.domain.port.outbound.persistence.UserRepository;
import com.enterprise.knowledge.infrastructure.exception.BusinessException;
import com.enterprise.knowledge.infrastructure.security.jwt.JwtProperties;
import com.enterprise.knowledge.infrastructure.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private JwtProperties jwtProperties;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = new User(1L, "uuid-1", "jdoe", "jdoe@enterprise.com", "hashed-pw",
                "John", "Doe", "Engineering", true, false, 0, null,
                Set.of(new Role(1L, Role.EMPLOYEE, "Employee")));
    }

    @Test
    void authenticate_withValidCredentials_returnsTokenPair() {
        when(userRepository.findByUsernameOrEmail("jdoe")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("correct-password", "hashed-pw")).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(activeUser);
        when(jwtTokenProvider.generateAccessToken(any(User.class))).thenReturn("mock-access-token");
        when(jwtProperties.refreshTokenExpiration()).thenReturn(604_800_000L);
        when(jwtProperties.accessTokenExpiration()).thenReturn(900_000L);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuthenticateUserUseCase.AuthResult result =
                authenticationService.authenticate("jdoe", "correct-password", "127.0.0.1", "JUnit");

        assertThat(result.accessToken()).isEqualTo("mock-access-token");
        assertThat(result.refreshToken()).isNotBlank();
        assertThat(result.user().username()).isEqualTo("jdoe");
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    void authenticate_withWrongPassword_throwsAndIncrementsFailedAttempts() {
        when(userRepository.findByUsernameOrEmail("jdoe")).thenReturn(Optional.of(activeUser));
        when(passwordEncoder.matches("wrong-password", "hashed-pw")).thenReturn(false);

        assertThatThrownBy(() ->
                authenticationService.authenticate("jdoe", "wrong-password", "127.0.0.1", "JUnit"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid username or password");

        verify(userRepository).save(argThat(u -> u.failedAttempts() == 1));
    }

    @Test
    void authenticate_withLockedAccount_throwsAccountLocked() {
        User locked = new User(1L, "uuid-1", "jdoe", "jdoe@enterprise.com", "hashed-pw",
                "John", "Doe", "Engineering", true, true, 5, null,
                Set.of(new Role(1L, Role.EMPLOYEE, "Employee")));
        when(userRepository.findByUsernameOrEmail("jdoe")).thenReturn(Optional.of(locked));

        assertThatThrownBy(() ->
                authenticationService.authenticate("jdoe", "any-password", "127.0.0.1", "JUnit"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("locked");

        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void authenticate_withUnknownUsername_throwsInvalidCredentials() {
        when(userRepository.findByUsernameOrEmail("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                authenticationService.authenticate("ghost", "any-password", "127.0.0.1", "JUnit"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid username or password");
    }

    @Test
    void refresh_withExpiredToken_throwsInvalidRefreshToken() {
        RefreshToken expired = new RefreshToken(1L, "old-token", 1L,
                Instant.now().minusSeconds(10), false, Instant.now().minusSeconds(1000), "127.0.0.1", "JUnit");
        when(refreshTokenRepository.findByToken("old-token")).thenReturn(Optional.of(expired));

        assertThatThrownBy(() ->
                authenticationService.refresh("old-token", "127.0.0.1", "JUnit"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("expired or revoked");
    }

    @Test
    void logout_revokesRefreshToken() {
        authenticationService.logout("some-token");
        verify(refreshTokenRepository).revokeByToken("some-token");
    }
}