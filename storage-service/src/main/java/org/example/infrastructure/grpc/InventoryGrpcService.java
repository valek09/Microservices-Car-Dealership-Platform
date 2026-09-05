package org.example.infrastructure.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.service.CarService;
import org.example.domain.entities.Car;
import org.example.domain.entities.enums.CarStatus;
import org.example.domain.exception.EntityNotFoundException;
import org.example.grpc.inventory.GetAvailableCarByIdRequest;
import org.example.grpc.inventory.GetAvailableCarByIdResponse;
import org.example.grpc.inventory.GetAvailableCarsRequest;
import org.example.grpc.inventory.GetAvailableCarsResponse;
import org.example.grpc.inventory.InventoryServiceGrpc;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryGrpcService extends InventoryServiceGrpc.InventoryServiceImplBase {

    private final CarService carService;
    private final GrpcCarMapper grpcCarMapper;

    @Override
    public void getAvailableCars(GetAvailableCarsRequest request, StreamObserver<GetAvailableCarsResponse> responseObserver) {
        List<Car> availableCars = carService.listAvailable();
        log.info("gRPC getAvailableCars request received, returning {} cars", availableCars.size());

        responseObserver.onNext(GetAvailableCarsResponse.newBuilder()
                .addAllCars(availableCars.stream().map(grpcCarMapper::toProto).toList())
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public void getAvailableCarById(GetAvailableCarByIdRequest request, StreamObserver<GetAvailableCarByIdResponse> responseObserver) {
        try {
            UUID carId = UUID.fromString(request.getId());
            Car car = carService.getById(carId);
            if (car.getStatus() != CarStatus.AVAILABLE) {
                throw new EntityNotFoundException("Available car not found " + carId);
            }

            log.info("gRPC getAvailableCarById request received for carId={}", carId);
            responseObserver.onNext(GetAvailableCarByIdResponse.newBuilder()
                    .setCar(grpcCarMapper.toProto(car))
                    .build());
            responseObserver.onCompleted();
        } catch (IllegalArgumentException exception) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Invalid car id: " + request.getId())
                    .withCause(exception)
                    .asRuntimeException());
        } catch (EntityNotFoundException exception) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(exception.getMessage())
                    .withCause(exception)
                    .asRuntimeException());
        }
    }
}
