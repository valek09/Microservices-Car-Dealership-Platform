package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.ComponentStock;
import org.example.domain.repository.ComponentStockRepository;
import org.example.infrastructure.persistence.dao.ComponentStockJpaDao;
import org.example.infrastructure.persistence.mapper.ComponentStockPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaComponentStockRepository implements ComponentStockRepository {

    private final ComponentStockJpaDao componentStockJpaDao;
    private final ComponentStockPersistenceMapper componentStockPersistenceMapper;

    public JpaComponentStockRepository(ComponentStockJpaDao componentStockJpaDao,
                                       ComponentStockPersistenceMapper componentStockPersistenceMapper) {
        this.componentStockJpaDao = componentStockJpaDao;
        this.componentStockPersistenceMapper = componentStockPersistenceMapper;
    }

    @Override
    @Transactional
    public ComponentStock save(ComponentStock componentStock) {
        return componentStockPersistenceMapper.toDomainEntity(
                componentStockJpaDao.save(componentStockPersistenceMapper.toJpaEntity(componentStock))
        );
    }

    @Override
    public Optional<ComponentStock> findByComponentId(UUID componentId) {
        return componentStockJpaDao.findByIdAndRemovedFalse(componentId)
                .map(componentStockPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<ComponentStock> findAllByComponentIds(Set<UUID> componentIds) {
        if (componentIds == null || componentIds.isEmpty()) {
            return List.of();
        }

        return componentStockJpaDao.findAllByIdInAndRemovedFalse(componentIds).stream()
                .map(componentStockPersistenceMapper::toDomainEntity)
                .toList();
    }
}
