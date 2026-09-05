package org.example.infrastructure.grpc;

import org.example.domain.entities.Car;
import org.example.domain.entities.CarModel;
import org.example.domain.entities.ComponentOption;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class GrpcCarMapper {

    public org.example.grpc.inventory.ComponentOption toProto(ComponentOption componentOption) {
        return org.example.grpc.inventory.ComponentOption.newBuilder()
                .setId(componentOption.getId().toString())
                .setType(componentOption.getType().name())
                .setName(componentOption.getName())
                .setSurcharge(componentOption.getSurcharge())
                .addAllCompatibleModelIds(componentOption.getCompatibleModelIds().stream().map(UUID::toString).toList())
                .build();
    }

    public org.example.grpc.inventory.CarModel toProto(CarModel model) {
        return org.example.grpc.inventory.CarModel.newBuilder()
                .setId(model.getId().toString())
                .setName(model.getName())
                .setBasePrice(model.getBasePrice())
                .setEnginePower(model.getEnginePower())
                .setEngineVolume(model.getEngineVolume())
                .setBodyType(model.getBodyType().name())
                .setBrand(model.getBrand().name())
                .setDriveType(model.getDriveType().name())
                .setFuelType(model.getFuelType().name())
                .setTransmissionType(model.getTransmissionType().name())
                .addAllBaseComponents(model.getBaseComponents().stream().map(this::toProto).toList())
                .build();
    }

    public org.example.grpc.inventory.Car toProto(Car car) {
        return org.example.grpc.inventory.Car.newBuilder()
                .setId(car.getId().toString())
                .setVin(car.getVin())
                .setPrice(car.getPrice())
                .setColor(car.getColor())
                .setStatus(car.getStatus().name())
                .setModel(toProto(car.getModel()))
                .addAllInstalledComponents(car.getInstalledComponents().stream().map(this::toProto).toList())
                .build();
    }
}
