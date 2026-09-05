package org.example;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.example.domain.entities.Car;
import org.example.domain.entities.enums.CarStatus;
import org.example.domain.repository.CarRepository;
import org.example.grpc.inventory.GetAvailableCarByIdRequest;
import org.example.grpc.inventory.GetAvailableCarsRequest;
import org.example.grpc.inventory.InventoryServiceGrpc;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class StorageGrpcServerIT extends AbstractIntegrationTest {

    private static final UUID AVAILABLE_CAR_ID = UUID.fromString("d1000000-0000-0000-0000-000000000001");

    @Autowired
    private CarRepository carRepository;

    @Test
    void getAvailableCarsReturnsOnlyAvailableCars() {
        createCarWithStatus(CarStatus.RESERVED);

        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 19092).usePlaintext().build();
        try {
            InventoryServiceGrpc.InventoryServiceBlockingStub stub = InventoryServiceGrpc.newBlockingStub(channel);

            var response = stub.getAvailableCars(GetAvailableCarsRequest.newBuilder().build());

            assertThat(response.getCarsList()).isNotEmpty();
            assertThat(response.getCarsList())
                    .allMatch(car -> car.getStatus().equals(CarStatus.AVAILABLE.name()));
        } finally {
            channel.shutdownNow();
        }
    }

    @Test
    void getAvailableCarByIdReturnsNotFoundForReservedCar() {
        Car reservedCar = createCarWithStatus(CarStatus.RESERVED);

        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 19092).usePlaintext().build();
        try {
            InventoryServiceGrpc.InventoryServiceBlockingStub stub = InventoryServiceGrpc.newBlockingStub(channel);

            assertThatThrownBy(() -> stub.getAvailableCarById(
                    GetAvailableCarByIdRequest.newBuilder().setId(reservedCar.getId().toString()).build()
            )).hasMessageContaining("NOT_FOUND");
        } finally {
            channel.shutdownNow();
        }
    }

    @Test
    void getAvailableCarByIdReturnsExpectedCar() {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 19092).usePlaintext().build();
        try {
            InventoryServiceGrpc.InventoryServiceBlockingStub stub = InventoryServiceGrpc.newBlockingStub(channel);

            var response = stub.getAvailableCarById(
                    GetAvailableCarByIdRequest.newBuilder().setId(AVAILABLE_CAR_ID.toString()).build()
            );

            assertThat(response.getCar().getId()).isEqualTo(AVAILABLE_CAR_ID.toString());
            assertThat(response.getCar().getStatus()).isEqualTo(CarStatus.AVAILABLE.name());
        } finally {
            channel.shutdownNow();
        }
    }

    private Car createCarWithStatus(CarStatus status) {
        Car templateCar = carRepository.findById(AVAILABLE_CAR_ID).orElseThrow();
        return carRepository.save(new Car(
                UUID.randomUUID(),
                "VINTEST" + UUID.randomUUID().toString().replace("-", "").substring(0, 10),
                templateCar.getPrice(),
                templateCar.getColor(),
                templateCar.getModel(),
                templateCar.getInstalledComponents(),
                status
        ));
    }
}
