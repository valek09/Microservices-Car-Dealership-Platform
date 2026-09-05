package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.CustomCarOrder;
import org.example.domain.repository.CustomOrderRepository;
import org.example.infrastructure.persistence.dao.CustomCarOrderJpaDao;
import org.example.infrastructure.persistence.mapper.CustomCarOrderPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaCustomOrderRepository implements CustomOrderRepository {

    private final CustomCarOrderJpaDao customOrderJpaDao;
    private final CustomCarOrderPersistenceMapper customOrderPersistenceMapper;

    public JpaCustomOrderRepository(CustomCarOrderJpaDao customOrderJpaDao,
                                    CustomCarOrderPersistenceMapper customOrderPersistenceMapper) {
        this.customOrderJpaDao = customOrderJpaDao;
        this.customOrderPersistenceMapper = customOrderPersistenceMapper;
    }

    @Override
    @Transactional
    public CustomCarOrder save(CustomCarOrder order) {
        return customOrderPersistenceMapper.toDomainEntity(
                customOrderJpaDao.save(customOrderPersistenceMapper.toJpaEntity(order))
        );
    }

    @Override
    public Optional<CustomCarOrder> findById(UUID id) {
        return customOrderJpaDao.findByIdAndRemovedFalse(id)
                .map(customOrderPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<CustomCarOrder> findAll() {
        return customOrderJpaDao.findAllByRemovedFalse().stream()
                .map(customOrderPersistenceMapper::toDomainEntity)
                .toList();
    }
}
