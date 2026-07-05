// application/dto/request/LoginRequest.java
package com.enterprise.knowledge.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Login request payload. `usernameOrEmail` intentionally accepts either,
 * matching AuthenticateUserUseCase's contract — improves UX without
 * complicating the API surface with two separate endpoints.
 */
public record LoginRequest(

        @NotBlank(message = "Username or email is required")
        String usernameOrEmail,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
        String password
) {}