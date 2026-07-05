// domain/port/outbound/persistence/UserRepository.java 
package com.enterprise.knowledge.domain.port.outbound.persistence;

import com.enterprise.knowledge.domain.model.user.User;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String usernameOrEmail);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    User save(User user);
}