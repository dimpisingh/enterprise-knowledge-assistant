// application/dto/request/RefreshTokenRequest.java
package com.enterprise.knowledge.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(

        @NotBlank(message = "Refresh token is required")
        String refreshToken
) {}