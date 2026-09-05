package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.application.security.CurrentUserService;
import org.example.domain.entities.Car;
import org.example.domain.entities.TestDriveRequest;
import org.example.domain.entities.User;
import org.example.domain.entities.enums.CarStatus;
import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.repository.CarRepository;
import org.example.domain.repository.TestDriveRequestRepository;
import org.example.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TestDriveService {

    private final TestDriveRequestRepository testDriveRepository;
    private final CarRepository carRepository;
    private final CurrentUserService currentUserService;

    public TestDriveRequest create(UUID carId, LocalDateTime startTime) {
        User client = currentUserService.getCurrentUser();
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found: " + carId));

        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new DomainValidationException("Car is not available for test drive");
        }

        boolean alreadyBooked = testDriveRepository.findAll().stream()
                .anyMatch(request ->
                        request.getCar().getId().equals(carId)
                                && request.getStartTime().equals(startTime)
                );

        if (alreadyBooked) {
            throw new DomainValidationException("Car is already booked for this time");
        }

        TestDriveRequest request = new TestDriveRequest(
                UUID.randomUUID(),
                car,
                startTime,
                client
                );

        return testDriveRepository.save(request);
    }

    public List<TestDriveRequest> listAll() {
        return testDriveRepository.findAll();
    }

    public List<TestDriveRequest> findByClient(UUID clientId) {
        return testDriveRepository.findAll().stream()
                .filter(request -> request.getClient().getId().equals(clientId))
                .toList();
    }

    public List<TestDriveRequest> findByCar(UUID carId) {
        return testDriveRepository.findAll().stream()
                .filter(request -> request.getCar().getId().equals(carId))
                .toList();
    }
}
