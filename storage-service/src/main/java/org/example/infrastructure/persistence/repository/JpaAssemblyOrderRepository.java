package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.AssemblyOrder;
import org.example.domain.repository.AssemblyOrderRepository;
import org.example.infrastructure.persistence.dao.AssemblyOrderJpaDao;
import org.example.infrastructure.persistence.mapper.AssemblyOrderPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaAssemblyOrderRepository implements AssemblyOrderRepository {

    private final AssemblyOrderJpaDao assemblyOrderJpaDao;
    private final AssemblyOrderPersistenceMapper assemblyOrderPersistenceMapper;

    public JpaAssemblyOrderRepository(AssemblyOrderJpaDao assemblyOrderJpaDao,
                                      AssemblyOrderPersistenceMapper assemblyOrderPersistenceMapper) {
        this.assemblyOrderJpaDao = assemblyOrderJpaDao;
        this.assemblyOrderPersistenceMapper = assemblyOrderPersistenceMapper;
    }

    @Override
    @Transactional
    public AssemblyOrder save(AssemblyOrder assemblyOrder) {
        return assemblyOrderPersistenceMapper.toDomainEntity(
                assemblyOrderJpaDao.save(assemblyOrderPersistenceMapper.toJpaEntity(assemblyOrder))
        );
    }

    @Override
    public Optional<AssemblyOrder> findById(UUID id) {
        return assemblyOrderJpaDao.findByIdAndRemovedFalse(id)
                .map(assemblyOrderPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<AssemblyOrder> findAll() {
        return assemblyOrderJpaDao.findAllByRemovedFalse().stream()
                .map(assemblyOrderPersistenceMapper::toDomainEntity)
                .toList();
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        assemblyOrderJpaDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            assemblyOrderJpaDao.save(entity);
        });
    }
}
