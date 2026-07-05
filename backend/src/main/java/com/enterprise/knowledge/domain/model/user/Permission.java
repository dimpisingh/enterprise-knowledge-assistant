// domain/model/user/Permission.java
package com.enterprise.knowledge.domain.model.user;

/**
 * Reserved for future fine-grained authorization (e.g. DOCUMENT_DELETE,
 * ANALYTICS_VIEW). Not wired into Sprint 2's role-based checks — included
 * now only to match the Sprint 1 folder contract without introducing
 * unused complexity into the active auth flow.
 */
public record Permission(Long id, String name, String description) {
}