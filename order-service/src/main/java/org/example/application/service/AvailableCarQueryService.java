package org.example.application.service;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.exception.UpstreamServiceUnavailableException;
import org.example.grpc.inventory.GetAvailableCarByIdRequest;
import org.example.grpc.inventory.GetAvailableCarsRequest;
import org.example.grpc.inventory.InventoryServiceGrpc;
import org.example.infrastructure.grpc.GrpcCarMapper;
import org.example.presentation.dto.CarDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AvailableCarQueryService {

    private final InventoryServiceGrpc.InventoryServiceBlockingStub inventoryServiceBlockingStub;
    private final GrpcCarMapper grpcCarMapper;

    @Value("${app.grpc.storage.timeout-ms}")
    private long timeoutMs;

    public List<CarDto> listAvailableCars() {
        try {
            log.info("Calling storage-service gRPC getAvailableCars");
            return inventoryServiceBlockingStub
                    .withDeadlineAfter(timeoutMs, TimeUnit.MILLISECONDS)
                    .getAvailableCars(GetAvailableCarsRequest.newBuilder().build())
                    .getCarsList()
                    .stream()
                    .map(grpcCarMapper::toDto)
                    .collect(Collectors.toList());
        } catch (StatusRuntimeException exception) {
            throw mapGrpcException("Failed to fetch available cars from storage-service", exception);
        }
    }

    public CarDto getAvailableCarById(String carId) {
        try {
            log.info("Calling storage-service gRPC getAvailableCarById for carId={}", carId);
            return grpcCarMapper.toDto(
                    inventoryServiceBlockingStub
                            .withDeadlineAfter(timeoutMs, TimeUnit.MILLISECONDS)
                            .getAvailableCarById(GetAvailableCarByIdRequest.newBuilder().setId(carId).build())
                            .getCar()
            );
        } catch (StatusRuntimeException exception) {
            throw mapGrpcException("Failed to fetch available car from storage-service", exception);
        }
    }

    private RuntimeException mapGrpcException(String message, StatusRuntimeException exception) {
        Status.Code code = exception.getStatus().getCode();
        if (code == Status.Code.NOT_FOUND) {
            return new EntityNotFoundException(exception.getStatus().getDescription());
        }
        if (code == Status.Code.INVALID_ARGUMENT) {
            return new IllegalArgumentException(exception.getStatus().getDescription(), exception);
        }
        if (code == Status.Code.DEADLINE_EXCEEDED || code == Status.Code.UNAVAILABLE) {
            return new UpstreamServiceUnavailableException(message, exception);
        }
        return new UpstreamServiceUnavailableException(message + ": " + code.name(), exception);
    }
}
