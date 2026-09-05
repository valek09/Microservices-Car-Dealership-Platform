package org.example.presentation.mapper;

import org.example.domain.entities.AssemblyOrder;
import org.example.domain.entities.Car;
import org.example.domain.entities.CarConfiguration;
import org.example.domain.entities.CarModel;
import org.example.domain.entities.ComponentOption;
import org.example.domain.entities.User;
import org.example.presentation.dto.AssemblyOrderDto;
import org.example.presentation.dto.CarConfigurationDto;
import org.example.presentation.dto.CarDto;
import org.example.presentation.dto.CarModelDto;
import org.example.presentation.dto.ComponentOptionDto;
import org.example.presentation.dto.UserDto;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ApiMapper {

    public ComponentOptionDto toDto(ComponentOption componentOption) {
        return new ComponentOptionDto(
                componentOption.getId(),
                componentOption.getType(),
                componentOption.getName(),
                componentOption.getSurcharge(),
                componentOption.getCompatibleModelIds()
        );
    }

    public CarModelDto toDto(CarModel model) {
        return new CarModelDto(
                model.getId(),
                model.getName(),
                model.getBasePrice(),
                model.getEnginePower(),
                model.getEngineVolume(),
                model.getBodyType(),
                model.getBrand(),
                model.getDriveType(),
                model.getFuelType(),
                model.getTransmissionType(),
                model.getBaseComponents().stream().map(this::toDto).collect(java.util.stream.Collectors.toSet())
        );
    }

    public CarDto toDto(Car car) {
        return new CarDto(
                car.getId(),
                car.getVin(),
                car.getPrice(),
                car.getColor(),
                car.getStatus(),
                toDto(car.getModel()),
                car.getInstalledComponents().stream().map(this::toDto).collect(java.util.stream.Collectors.toSet())
        );
    }

    public UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getFullName(), user.getRole());
    }

    public CarConfigurationDto toDto(CarConfiguration configuration) {
        Set<ComponentOptionDto> selectedComponents = configuration.getSelectedComponents().values().stream()
                .map(this::toDto)
                .collect(java.util.stream.Collectors.toSet());
        return new CarConfigurationDto(toDto(configuration.getModel()), selectedComponents, configuration.calculateTotalPrice());
    }

    public AssemblyOrderDto toDto(AssemblyOrder assemblyOrder) {
        return new AssemblyOrderDto(
                assemblyOrder.getId(),
                assemblyOrder.getSourceOrderId(),
                assemblyOrder.getSourceOrderType(),
                assemblyOrder.getCarId(),
                assemblyOrder.getModelId(),
                assemblyOrder.getComponentIds(),
                toDto(assemblyOrder.getWarehouseWorker()),
                assemblyOrder.getCreatedAt(),
                assemblyOrder.getUpdatedAt(),
                assemblyOrder.getStatus(),
                assemblyOrder.isRemoved()
        );
    }
}
