package org.example.infrastructure.persistence.repository;

import org.example.domain.entities.TestDriveRequest;
import org.example.domain.repository.TestDriveRequestRepository;
import org.example.infrastructure.persistence.dao.TestDriveRequestJpaDao;
import org.example.infrastructure.persistence.mapper.TestDriveRequestPersistenceMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@Transactional(readOnly = true)
public class JpaTestDriveRequestRepository implements TestDriveRequestRepository {

    private final TestDriveRequestJpaDao testDriveRequestJpaDao;
    private final TestDriveRequestPersistenceMapper testDriveRequestPersistenceMapper;

    public JpaTestDriveRequestRepository(TestDriveRequestJpaDao testDriveRequestJpaDao,
                                         TestDriveRequestPersistenceMapper testDriveRequestPersistenceMapper) {
        this.testDriveRequestJpaDao = testDriveRequestJpaDao;
        this.testDriveRequestPersistenceMapper = testDriveRequestPersistenceMapper;
    }

    @Override
    @Transactional
    public TestDriveRequest save(TestDriveRequest request) {
        testDriveRequestJpaDao.save(testDriveRequestPersistenceMapper.toJpaEntity(request));
        return request;
    }

    @Override
    public Optional<TestDriveRequest> findById(UUID id) {
        return testDriveRequestJpaDao.findByIdAndRemovedFalse(id)
                .map(testDriveRequestPersistenceMapper::toDomainEntity);
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return testDriveRequestJpaDao.findAllByRemovedFalse().stream()
                .map(testDriveRequestPersistenceMapper::toDomainEntity)
                .toList();
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        testDriveRequestJpaDao.findByIdAndRemovedFalse(id).ifPresent(entity -> {
            entity.setRemoved(true);
            testDriveRequestJpaDao.save(entity);
        });
    }

    @Override
    public boolean existById(UUID id) {
        return testDriveRequestJpaDao.existsByIdAndRemovedFalse(id);
    }
}
