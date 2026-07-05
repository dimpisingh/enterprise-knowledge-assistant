// src/test/java/com/enterprise/knowledge/unit/security/JwtTokenProviderTest.java
package com.enterprise.knowledge.unit.security;

import com.enterprise.knowledge.domain.model.user.Role;
import com.enterprise.knowledge.domain.model.user.User;
import com.enterprise.knowledge.infrastructure.security.jwt.JwtProperties;
import com.enterprise.knowledge.infrastructure.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private final JwtProperties properties = new JwtProperties(
            "TestSecretKeyThatIsAtLeast256BitsLongForTestingPurposesOnly!",
            900_000L,
            604_800_000L,
            "Bearer ",
            "Authorization"
    );

    private final JwtTokenProvider provider = new JwtTokenProvider(properties);

    @Test
    void generateAccessToken_includesExpectedClaims() {
        User user = new User(1L, "uuid-1", "jdoe", "jdoe@enterprise.com", "hash",
                "John", "Doe", "Engineering", true, false, 0, null,
                Set.of(new Role(1L, Role.ADMIN, "Admin")));

        String token = provider.generateAccessToken(user);
        Claims claims = provider.validateAndParseClaims(token);

        assertThat(claims.getSubject()).isEqualTo("jdoe");
        assertThat(claims.get("userId", Integer.class)).isEqualTo(1);
        assertThat((List<String>) claims.get("roles", List.class)).contains(Role.ADMIN);
    }

    @Test
    void isValid_returnsFalseForTamperedToken() {
        User user = new User(1L, "uuid-1", "jdoe", "jdoe@enterprise.com", "hash",
                "John", "Doe", "Engineering", true, false, 0, null,
                Set.of(new Role(1L, Role.EMPLOYEE, "Employee")));

        String token = provider.generateAccessToken(user);
        String tampered = token.substring(0, token.length() - 5) + "AAAAA";

        assertThat(provider.isValid(tampered)).isFalse();
    }

    @Test
    void isValid_returnsFalseForGarbageInput() {
        assertThat(provider.isValid("not-a-jwt-at-all")).isFalse();
    }
}