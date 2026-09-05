package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.User;
import org.example.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    public UserJpaEntity toJpaEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.getId());
        entity.setFullName(user.getFullName());
        entity.setKeycloakSubject(user.getKeycloakSubject());
        entity.setRole(user.getRole());
        entity.setRemoved(false);
        return entity;
    }

    public UserJpaEntity toReferenceEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.getId());
        return entity;
    }

    public User toDomainEntity(UserJpaEntity entity) {
        return new User(entity.getId(), entity.getKeycloakSubject(), entity.getFullName(), entity.getRole());
    }
}
