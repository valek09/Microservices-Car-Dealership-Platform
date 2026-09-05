package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.User;
import org.example.domain.repository.UserRepository;
import org.example.infrastructure.persistence.dao.UserJpaDao;
import org.example.infrastructure.persistence.mapper.UserPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaUserRepository implements UserRepository {

    private final UserJpaDao userJpaDao;
    private final UserPersistenceMapper userPersistenceMapper;

    public JpaUserRepository(UserJpaDao userJpaDao, UserPersistenceMapper userPersistenceMapper) {
        this.userJpaDao = userJpaDao;
        this.userPersistenceMapper = userPersistenceMapper;
    }

    @Override
    @Transactional
    public User save(User user) {
        return userPersistenceMapper.toDomainEntity(
                userJpaDao.save(userPersistenceMapper.toJpaEntity(user))
        );
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userJpaDao.findByIdAndRemovedFalse(id)
                .map(userPersistenceMapper::toDomainEntity);
    }

    @Override
    public Optional<User> findByKeycloakSubject(String keycloakSubject) {
        return userJpaDao.findByKeycloakSubjectAndRemovedFalse(keycloakSubject)
                .map(userPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<User> findAll() {
        return userJpaDao.findAllByRemovedFalse().stream()
                .map(userPersistenceMapper::toDomainEntity)
                .toList();
    }

    @Override
    public boolean existById(UUID id) {
        return userJpaDao.existsByIdAndRemovedFalse(id);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        userJpaDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            userJpaDao.save(entity);
        });
    }
}
