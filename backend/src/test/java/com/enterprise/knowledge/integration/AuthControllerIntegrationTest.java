// src/test/java/com/enterprise/knowledge/integration/AuthControllerIntegrationTest.java
package com.enterprise.knowledge.integration;

import com.enterprise.knowledge.application.dto.request.LoginRequest;
import com.enterprise.knowledge.application.dto.request.RegisterRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full-stack integration test using TestContainers PostgreSQL (see
 * application-test.yml and BaseIntegrationTest for container lifecycle).
 * Verifies the actual HTTP contract, not just internal wiring.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void register_thenLogin_succeeds() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest(
                "integrationuser", "integration@enterprise.com", "SecureP@ss1",
                "Integration", "Tester", "QA");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));

        LoginRequest loginRequest = new LoginRequest("integrationuser", "SecureP@ss1");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.user.username").value("integrationuser"));
    }

    @Test
    void login_withWrongPassword_returns401() throws Exception {
        LoginRequest loginRequest = new LoginRequest("nonexistent", "WrongPassword1!");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("INVALID_CREDENTIALS"));
    }

    @Test
    void register_withWeakPassword_returns400ValidationError() throws Exception {
        RegisterRequest weak = new RegisterRequest(
                "weakpassuser", "weak@enterprise.com", "weak", "Weak", "Pass", "QA");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(weak)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
    }
}