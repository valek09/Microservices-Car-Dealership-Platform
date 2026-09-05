package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exception.DomainValidationException;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
public final class TestDriveRequest {
    @EqualsAndHashCode.Include
    private final UUID id;
    private final Car car;
    private final LocalDateTime startTime;
    private final User client;

    public TestDriveRequest(UUID id, Car car, LocalDateTime startTime, User client) {
        if (id == null) {
            throw new DomainValidationException("TestDriveRequest id is null");
        }
        if (client == null) {
            throw new DomainValidationException("Client is null");
        }
        if (!client.isClient()) {
            throw new DomainValidationException("Only client can create test drive request");
        }
        if (car == null) {
            throw new DomainValidationException("Car is null");
        }
        if (startTime == null) {
            throw new DomainValidationException("Start time is null");
        }
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new DomainValidationException("Test drive time cannot be in the past");
        }

        this.car = car;
        this.client = client;
        this.id = id;
        this.startTime = startTime;
    }
}
