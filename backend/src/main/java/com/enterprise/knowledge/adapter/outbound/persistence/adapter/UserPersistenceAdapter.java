// adapter/outbound/persistence/adapter/UserPersistenceAdapter.java
package com.enterprise.knowledge.adapter.outbound.persistence.adapter;

import com.enterprise.knowledge.adapter.outbound.persistence.entity.RoleEntity;
import com.enterprise.knowledge.adapter.outbound.persistence.entity.UserEntity;
import com.enterprise.knowledge.adapter.outbound.persistence.jpa.RoleJpaRepository;
import com.enterprise.knowledge.adapter.outbound.persistence.jpa.UserJpaRepository;
import com.enterprise.knowledge.domain.model.user.Role;
import com.enterprise.knowledge.domain.model.user.User;
import com.enterprise.knowledge.domain.port.outbound.persistence.UserRepository;
import com.enterprise.knowledge.infrastructure.exception.BusinessException;
import com.enterprise.knowledge.infrastructure.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implements the domain's UserRepository port using Spring Data JPA.
 *
 * <p>Role resolution: when saving a user, role names on the domain object
 * are resolved to existing RoleEntity rows rather than creating new ones —
 * roles are a fixed, seeded set (see Sprint 1's V1 migration seed data),
 * never created ad-hoc by user registration.
 */
@Component
@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepository {

    private final UserJpaRepository userJpaRepository;
    private final RoleJpaRepository roleJpaRepository;
    private final UserMapper userMapper;

    @Override
    public Optional<User> findById(Long id) {
        return userJpaRepository.findById(id).map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userJpaRepository.findByUsername(username).map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpaRepository.findByEmail(email).map(userMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsernameOrEmail(String usernameOrEmail) {
        return userJpaRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .map(userMapper::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }

    @Override
    public User save(User user) {
        UserEntity entity = (user.id() != null)
                ? userJpaRepository.findById(user.id())
                    .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found for update"))
                : new UserEntity();

        userMapper.updateEntityFromDomain(user, entity);
        entity.setRoles(resolveRoleEntities(user.roles()));

        UserEntity saved = userJpaRepository.save(entity);
        return userMapper.toDomain(saved);
    }

    private Set<RoleEntity> resolveRoleEntities(Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return Set.of();
        }
        return roles.stream()
                .map(role -> roleJpaRepository.findByName(role.name())
                        .orElseThrow(() -> new BusinessException("ROLE_NOT_FOUND", "Role not found: " + role.name())))
                .collect(Collectors.toSet());
    }
}