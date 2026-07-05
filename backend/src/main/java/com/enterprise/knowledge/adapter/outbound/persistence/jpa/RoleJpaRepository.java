// adapter/outbound/persistence/jpa/RoleJpaRepository.java
package com.enterprise.knowledge.adapter.outbound.persistence.jpa;

import com.enterprise.knowledge.adapter.outbound.persistence.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleJpaRepository extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByName(String name);
}