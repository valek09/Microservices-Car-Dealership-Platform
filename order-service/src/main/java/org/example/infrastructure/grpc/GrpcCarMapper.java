package org.example.infrastructure.grpc;

import org.example.domain.entities.enums.BodyType;
import org.example.domain.entities.enums.CarBrand;
import org.example.domain.entities.enums.CarStatus;
import org.example.domain.entities.enums.ComponentType;
import org.example.domain.entities.enums.DriveType;
import org.example.domain.entities.enums.FuelType;
import org.example.domain.entities.enums.TransmissionType;
import org.example.presentation.dto.CarDto;
import org.example.presentation.dto.CarModelDto;
import org.example.presentation.dto.ComponentOptionDto;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GrpcCarMapper {

    public ComponentOptionDto toDto(org.example.grpc.inventory.ComponentOption componentOption) {
        return new ComponentOptionDto(
                UUID.fromString(componentOption.getId()),
                ComponentType.valueOf(componentOption.getType()),
                componentOption.getName(),
                componentOption.getSurcharge(),
                componentOption.getCompatibleModelIdsList().stream().map(UUID::fromString).collect(Collectors.toSet())
        );
    }

    public CarModelDto toDto(org.example.grpc.inventory.CarModel model) {
        return new CarModelDto(
                UUID.fromString(model.getId()),
                model.getName(),
                model.getBasePrice(),
                model.getEnginePower(),
                model.getEngineVolume(),
                BodyType.valueOf(model.getBodyType()),
                CarBrand.valueOf(model.getBrand()),
                DriveType.valueOf(model.getDriveType()),
                FuelType.valueOf(model.getFuelType()),
                TransmissionType.valueOf(model.getTransmissionType()),
                model.getBaseComponentsList().stream().map(this::toDto).collect(Collectors.toSet())
        );
    }

    public CarDto toDto(org.example.grpc.inventory.Car car) {
        return new CarDto(
                UUID.fromString(car.getId()),
                car.getVin(),
                car.getPrice(),
                car.getColor(),
                CarStatus.valueOf(car.getStatus()),
                toDto(car.getModel()),
                car.getInstalledComponentsList().stream().map(this::toDto).collect(Collectors.toSet())
        );
    }
}
