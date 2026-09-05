package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.Car;
import org.example.domain.entities.enums.CarStatus;
import org.example.domain.filter.CarFilter;
import org.example.domain.repository.CarRepository;
import org.example.infrastructure.persistence.dao.CarJpaDao;
import org.example.infrastructure.persistence.dao.CarModelJpaDao;
import org.example.infrastructure.persistence.dao.ComponentOptionJpaDao;
import org.example.infrastructure.persistence.entity.CarJpaEntity;
import org.example.infrastructure.persistence.mapper.CarPersistenceMapper;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaCarRepository implements CarRepository {

    private final CarJpaDao carJpaDao;
    private final CarModelJpaDao carModelJpaDao;
    private final ComponentOptionJpaDao componentOptionJpaDao;
    private final CarPersistenceMapper carPersistenceMapper;

    public JpaCarRepository(CarJpaDao carJpaDao,
                            CarModelJpaDao carModelJpaDao,
                            ComponentOptionJpaDao componentOptionJpaDao,
                            CarPersistenceMapper carPersistenceMapper) {
        this.carJpaDao = carJpaDao;
        this.carModelJpaDao = carModelJpaDao;
        this.componentOptionJpaDao = componentOptionJpaDao;
        this.carPersistenceMapper = carPersistenceMapper;
    }

    @Override
    @Transactional
    public Car save(Car car) {
        CarJpaEntity entity = carPersistenceMapper.toJpaEntity(car);
        entity.setModel(carModelJpaDao.getReferenceById(car.getModel().getId()));
        entity.setInstalledComponents(resolveInstalledComponentReferences(car));
        CarJpaEntity savedEntity = carJpaDao.save(entity);
        return carPersistenceMapper.toDomainEntity(savedEntity);
    }

    @Override
    public Optional<Car> findById(UUID id) {
        return carJpaDao.findByIdAndRemovedFalse(id)
                .map(carPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<Car> findAll() {
        return carJpaDao.findAllByRemovedFalse().stream()
                .map(carPersistenceMapper::toDomainEntity)
                .toList();
    }

    @Override
    public List<Car> findAvailable() {
        return carJpaDao.findAllByStatusAndRemovedFalse(CarStatus.AVAILABLE).stream()
                .map(carPersistenceMapper::toDomainEntity)
                .toList();
    }

    @Override
    public List<Car> findAvailableByFilter(CarFilter filter) {
        Specification<CarJpaEntity> specification = isNotRemoved()
                .and(hasStatus(CarStatus.AVAILABLE))
                .and(matchesFilter(filter));

        return carJpaDao.findAll(specification).stream()
                .map(carPersistenceMapper::toDomainEntity)
                .toList();
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        carJpaDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            carJpaDao.save(entity);
        });
    }

    private Specification<CarJpaEntity> isNotRemoved() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isFalse(root.get("removed"));
    }

    private Specification<CarJpaEntity> hasStatus(CarStatus status) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), status);
    }

    private Specification<CarJpaEntity> matchesFilter(CarFilter filter) {
        if (filter == null) {
            return alwaysTrue();
        }

        Specification<CarJpaEntity> specification = alwaysTrue();

        if (filter.getMinPrice() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.ge(root.get("price"), filter.getMinPrice()));
        }
        if (filter.getMaxPrice() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.le(root.get("price"), filter.getMaxPrice()));
        }
        if (filter.getBrand() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("model").get("brand"), filter.getBrand()));
        }
        if (filter.getModelName() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(
                            criteriaBuilder.lower(root.get("model").get("name")),
                            filter.getModelName().toLowerCase()
                    ));
        }
        if (filter.getBodyType() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("model").get("bodyType"), filter.getBodyType()));
        }
        if (filter.getFuelType() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("model").get("fuelType"), filter.getFuelType()));
        }
        if (filter.getMinEnginePower() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.ge(root.get("model").get("enginePower"), filter.getMinEnginePower()));
        }
        if (filter.getMaxEnginePower() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.le(root.get("model").get("enginePower"), filter.getMaxEnginePower()));
        }
        if (filter.getMinEngineVolume() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.ge(root.get("model").get("engineVolume"), filter.getMinEngineVolume()));
        }
        if (filter.getMaxEngineVolume() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.le(root.get("model").get("engineVolume"), filter.getMaxEngineVolume()));
        }
        if (filter.getTransmissionType() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("model").get("transmissionType"), filter.getTransmissionType()));
        }
        if (filter.getDriveType() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("model").get("driveType"), filter.getDriveType()));
        }
        if (filter.getColor() != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(
                            criteriaBuilder.lower(root.get("color")),
                            filter.getColor().toLowerCase()
                    ));
        }

        return specification;
    }

    private Specification<CarJpaEntity> alwaysTrue() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
    }

    private Set<org.example.infrastructure.persistence.entity.ComponentOptionJpaEntity> resolveInstalledComponentReferences(Car car) {
        return car.getInstalledComponents().stream()
                .map(component -> componentOptionJpaDao.getReferenceById(component.getId()))
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }
}
