// domain/port/inbound/user/RegisterUserUseCase.java
package com.enterprise.knowledge.domain.port.inbound.user;

import com.enterprise.knowledge.domain.model.user.User;

/**
 * Use case: register a new user account.
 *
 * <p>Deliberately does NOT authenticate the user after registration —
 * separation of concerns. Whether registration auto-logs-in a user is a
 * product decision the controller/service can layer on top by composing
 * this with AuthenticateUserUseCase; the use case itself stays single-purpose.
 */
public interface RegisterUserUseCase {

    User register(RegistrationCommand command);

    record RegistrationCommand(
            String username,
            String email,
            String rawPassword,
            String firstName,
            String lastName,
            String department
    ) {}
}