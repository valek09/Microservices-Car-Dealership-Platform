package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.ComponentOption;
import org.example.domain.repository.ComponentOptionRepository;
import org.example.infrastructure.persistence.dao.ComponentOptionJpaDao;
import org.example.infrastructure.persistence.mapper.ComponentOptionPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaComponentOptionRepository implements ComponentOptionRepository {

    private final ComponentOptionJpaDao componentOptionJpaDao;
    private final ComponentOptionPersistenceMapper componentOptionPersistenceMapper;

    public JpaComponentOptionRepository(ComponentOptionJpaDao componentOptionJpaDao,
                                        ComponentOptionPersistenceMapper componentOptionPersistenceMapper) {
        this.componentOptionJpaDao = componentOptionJpaDao;
        this.componentOptionPersistenceMapper = componentOptionPersistenceMapper;
    }

    @Override
    public Optional<ComponentOption> findById(UUID id) {
        return componentOptionJpaDao.findByIdAndRemovedFalse(id)
                .map(componentOptionPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<ComponentOption> findAll() {
        return componentOptionJpaDao.findAllByRemovedFalse().stream()
                .map(componentOptionPersistenceMapper::toDomainEntity)
                .toList();
    }
}
