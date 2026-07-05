// domain/model/user/User.java
package com.enterprise.knowledge.domain.model.user;

import java.time.Instant;
import java.util.Set;

/**
 * Core domain model representing an authenticated user.
 *
 * <p>Deliberately framework-agnostic: no JPA, no Spring Security annotations.
 * This is the business's definition of a "user", independent of how it is
 * persisted or how authentication is technically implemented.
 *
 * <p>Immutable by design (Java record) — state transitions (e.g. locking an
 * account) produce a new User instance rather than mutating in place. This
 * eliminates a class of concurrency bugs and makes the domain easier to reason
 * about in a multi-threaded servlet environment.
 */
public record User(
        Long id,
        String uuid,
        String username,
        String email,
        String passwordHash,
        String firstName,
        String lastName,
        String department,
        boolean active,
        boolean locked,
        int failedAttempts,
        Instant lastLogin,
        Set<Role> roles
) {

    private static final int MAX_FAILED_ATTEMPTS = 5;

    /**
     * Business rule: a user can authenticate only if the account is active,
     * not locked, and has at least one role. Centralizing this rule here
     * (rather than scattering `if` checks in services) means it can never be
     * bypassed or duplicated inconsistently.
     */
    public boolean canAuthenticate() {
        return active && !locked && roles != null && !roles.isEmpty();
    }

    /**
     * Returns a new User with incremented failed-attempt counter, automatically
     * locking the account if the threshold is exceeded. Returning a new instance
     * (rather than mutating) keeps the domain model consistent with its
     * immutable design.
     */
    public User withFailedAttempt() {
        int attempts = this.failedAttempts + 1;
        boolean shouldLock = attempts >= MAX_FAILED_ATTEMPTS;
        return new User(id, uuid, username, email, passwordHash, firstName,
                lastName, department, active, shouldLock, attempts, lastLogin, roles);
    }

    public User withSuccessfulLogin() {
        return new User(id, uuid, username, email, passwordHash, firstName,
                lastName, department, active, locked, 0, Instant.now(), roles);
    }

    public boolean hasRole(String roleName) {
        return roles != null && roles.stream()
                .anyMatch(r -> r.name().equalsIgnoreCase(roleName));
    }
}