// adapter/inbound/rest/AuthController.java
package com.enterprise.knowledge.adapter.inbound.rest;

import com.enterprise.knowledge.application.dto.request.LoginRequest;
import com.enterprise.knowledge.application.dto.request.RefreshTokenRequest;
import com.enterprise.knowledge.application.dto.request.RegisterRequest;
import com.enterprise.knowledge.application.dto.response.ApiResponse;
import com.enterprise.knowledge.application.dto.response.AuthResponse;
import com.enterprise.knowledge.domain.model.user.User;
import com.enterprise.knowledge.domain.port.inbound.user.AuthenticateUserUseCase;
import com.enterprise.knowledge.domain.port.inbound.user.LogoutUseCase;
import com.enterprise.knowledge.domain.port.inbound.user.RefreshTokenUseCase;
import com.enterprise.knowledge.domain.port.inbound.user.RegisterUserUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST adapter for authentication. Deliberately depends on use-case
 * INTERFACES (domain.port.inbound), not on AuthenticationService directly —
 * this means the controller compiles and can be tested against a mock use
 * case without ever knowing AuthenticationService exists.
 */
@Tag(name = "Authentication", description = "Login, registration, token refresh, and logout")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticateUserUseCase authenticateUserUseCase;
    private final RegisterUserUseCase registerUserUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;

    @Operation(summary = "Authenticate with username/email and password")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        var result = authenticateUserUseCase.authenticate(
                request.usernameOrEmail(),
                request.password(),
                extractClientIp(httpRequest),
                httpRequest.getHeader("User-Agent")
        );

        return ResponseEntity.ok(ApiResponse.success(toAuthResponse(result), "Login successful"));
    }

    @Operation(summary = "Register a new user account")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest request) {
        registerUserUseCase.register(new RegisterUserUseCase.RegistrationCommand(
                request.username(),
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName(),
                request.department()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(null, "Registration successful. Please log in."));
    }

    @Operation(summary = "Exchange a refresh token for a new access/refresh token pair")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest) {

        var result = refreshTokenUseCase.refresh(
                request.refreshToken(),
                extractClientIp(httpRequest),
                httpRequest.getHeader("User-Agent")
        );

        return ResponseEntity.ok(ApiResponse.success(toAuthResponse(result), "Token refreshed"));
    }

    @Operation(summary = "Log out by revoking the refresh token")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        logoutUseCase.logout(request.refreshToken());
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully"));
    }

    private AuthResponse toAuthResponse(AuthenticateUserUseCase.AuthResult result) {
        User user = result.user();
        return new AuthResponse(
                result.accessToken(),
                result.refreshToken(),
                "Bearer",
                result.accessTokenExpiresInMs() / 1000,
                new AuthResponse.UserSummary(
                        user.uuid(),
                        user.username(),
                        user.email(),
                        user.firstName(),
                        user.lastName(),
                        user.roles().stream().map(r -> r.name()).toList()
                )
        );
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}