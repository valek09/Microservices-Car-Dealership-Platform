package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.CarModel;
import org.example.domain.repository.CarModelRepository;
import org.example.infrastructure.persistence.dao.CarModelJpaDao;
import org.example.infrastructure.persistence.mapper.CarModelPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaCarModelRepository implements CarModelRepository {

    private final CarModelJpaDao carModelJpaDao;
    private final CarModelPersistenceMapper carModelPersistenceMapper;

    public JpaCarModelRepository(CarModelJpaDao carModelJpaDao,
                                 CarModelPersistenceMapper carModelPersistenceMapper) {
        this.carModelJpaDao = carModelJpaDao;
        this.carModelPersistenceMapper = carModelPersistenceMapper;
    }

    @Override
    public Optional<CarModel> findById(UUID id) {
        return carModelJpaDao.findByIdAndRemovedFalse(id)
                .map(carModelPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<CarModel> findAll() {
        return carModelJpaDao.findAllByRemovedFalse().stream()
                .map(carModelPersistenceMapper::toDomainEntity)
                .toList();
    }
}
