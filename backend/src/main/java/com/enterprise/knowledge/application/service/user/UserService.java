// application/service/user/UserService.java
package com.enterprise.knowledge.application.service.user;

import com.enterprise.knowledge.domain.model.user.Role;
import com.enterprise.knowledge.domain.model.user.User;
import com.enterprise.knowledge.domain.port.inbound.user.RegisterUserUseCase;
import com.enterprise.knowledge.domain.port.outbound.persistence.UserRepository;
import com.enterprise.knowledge.infrastructure.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

/**
 * Handles user registration.
 *
 * <p>Why default role assignment happens HERE and not at the DB level:
 * assigning ROLE_EMPLOYEE by default is a business policy ("new signups are
 * employees, not admins, unless promoted"), not a data-integrity constraint.
 * Business policy belongs in the application/domain layer so it's visible,
 * testable, and changeable without a migration.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User register(RegistrationCommand command) {
        if (userRepository.existsByUsername(command.username())) {
            throw new BusinessException("USERNAME_TAKEN", "Username is already in use");
        }
        if (userRepository.existsByEmail(command.email())) {
            throw new BusinessException("EMAIL_TAKEN", "Email is already registered");
        }

        User newUser = new User(
                null,
                UUID.randomUUID().toString(),
                command.username(),
                command.email(),
                passwordEncoder.encode(command.rawPassword()),
                command.firstName(),
                command.lastName(),
                command.department(),
                true,
                false,
                0,
                null,
                Set.of(new Role(null, Role.EMPLOYEE, "Regular employee with standard access"))
        );

        User saved = userRepository.save(newUser);
        log.info("New user registered: username={}, department={}", saved.username(), saved.department());
        return saved;
    }
}