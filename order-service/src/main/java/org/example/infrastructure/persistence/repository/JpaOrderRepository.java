package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.InStockCarOrder;
import org.example.domain.repository.OrderRepository;
import org.example.infrastructure.persistence.dao.InStockCarOrderJpaDao;
import org.example.infrastructure.persistence.mapper.InStockCarOrderPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaOrderRepository implements OrderRepository {

    private final InStockCarOrderJpaDao orderJpaDao;
    private final InStockCarOrderPersistenceMapper orderPersistenceMapper;

    public JpaOrderRepository(InStockCarOrderJpaDao orderJpaDao,
                              InStockCarOrderPersistenceMapper orderPersistenceMapper) {
        this.orderJpaDao = orderJpaDao;
        this.orderPersistenceMapper = orderPersistenceMapper;
    }

    @Override
    @Transactional
    public InStockCarOrder save(InStockCarOrder order) {
        orderJpaDao.save(orderPersistenceMapper.toJpaEntity(order));
        return order;
    }

    @Override
    public Optional<InStockCarOrder> findById(UUID id) {
        return orderJpaDao.findByIdAndRemovedFalse(id)
                .map(orderPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<InStockCarOrder> findAll() {
        return orderJpaDao.findAllByRemovedFalse().stream()
                .map(orderPersistenceMapper::toDomainEntity)
                .toList();
    }
}
