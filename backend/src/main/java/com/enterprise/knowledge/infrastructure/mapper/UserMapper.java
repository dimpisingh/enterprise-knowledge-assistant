// infrastructure/mapper/UserMapper.java
package com.enterprise.knowledge.infrastructure.mapper;

import com.enterprise.knowledge.adapter.outbound.persistence.entity.RoleEntity;
import com.enterprise.knowledge.adapter.outbound.persistence.entity.UserEntity;
import com.enterprise.knowledge.domain.model.user.Role;
import com.enterprise.knowledge.domain.model.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Bridges UserEntity (JPA) and User (domain record).
 *
 * <p>updateEntityFromDomain intentionally excludes `roles` — role
 * resolution requires a repository lookup (see
 * UserPersistenceAdapter#resolveRoleEntities) which MapStruct cannot do on
 * its own, so roles are set explicitly by the adapter after mapping scalar
 * fields.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "uuid", expression = "java(entity.getUuid().toString())")
    @Mapping(target = "roles", source = "roles")
    User toDomain(UserEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromDomain(User domain, @MappingTarget UserEntity entity);

    default Role toDomainRole(RoleEntity entity) {
        return new Role(entity.getId(), entity.getName(), entity.getDescription());
    }

    default Set<Role> toDomainRoles(Set<RoleEntity> entities) {
        if (entities == null) return Set.of();
        return entities.stream().map(this::toDomainRole).collect(Collectors.toSet());
    }
}