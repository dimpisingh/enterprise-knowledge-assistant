// domain/model/user/Role.java
package com.enterprise.knowledge.domain.model.user;

/**
 * Represents a system role. Kept as a simple value type — roles in this
 * system are coarse-grained (ADMIN/EMPLOYEE) and don't carry complex
 * behavior, so a record is sufficient rather than a full entity with
 * identity semantics.
 */
public record Role(Long id, String name, String description) {

    public static final String ADMIN = "ROLE_ADMIN";
    public static final String EMPLOYEE = "ROLE_EMPLOYEE";
}