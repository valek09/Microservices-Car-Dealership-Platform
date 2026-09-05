package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.TestDriveRequest;
import org.example.infrastructure.persistence.entity.TestDriveRequestJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class TestDriveRequestPersistenceMapper {

    private final CarPersistenceMapper carPersistenceMapper;
    private final UserPersistenceMapper userPersistenceMapper;

    public TestDriveRequestPersistenceMapper(CarPersistenceMapper carPersistenceMapper,
                                             UserPersistenceMapper userPersistenceMapper) {
        this.carPersistenceMapper = carPersistenceMapper;
        this.userPersistenceMapper = userPersistenceMapper;
    }

    public TestDriveRequestJpaEntity toJpaEntity(TestDriveRequest request) {
        TestDriveRequestJpaEntity entity = new TestDriveRequestJpaEntity();
        entity.setId(request.getId());
        entity.setCar(carPersistenceMapper.toReferenceEntity(request.getCar()));
        entity.setClient(userPersistenceMapper.toReferenceEntity(request.getClient()));
        entity.setStartTime(request.getStartTime());
        entity.setRemoved(false);
        return entity;
    }

    public TestDriveRequest toDomainEntity(TestDriveRequestJpaEntity entity) {
        return new TestDriveRequest(
                entity.getId(),
                carPersistenceMapper.toDomainEntity(entity.getCar()),
                entity.getStartTime(),
                userPersistenceMapper.toDomainEntity(entity.getClient())
        );
    }
}
