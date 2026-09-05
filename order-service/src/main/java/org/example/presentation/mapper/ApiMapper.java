package org.example.presentation.mapper;

import org.example.domain.entities.Car;
import org.example.domain.entities.CarConfiguration;
import org.example.domain.entities.CarModel;
import org.example.domain.entities.ComponentOption;
import org.example.domain.entities.CustomCarOrder;
import org.example.domain.entities.InStockCarOrder;
import org.example.domain.entities.TestDriveRequest;
import org.example.domain.entities.User;
import org.example.presentation.dto.*;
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

    public InStockCarOrderDto toDto(InStockCarOrder order) {
        return new InStockCarOrderDto(
                order.getId(),
                toDto(order.getClient()),
                toDto(order.getManager()),
                toDto(order.getCar()),
                order.getStatus()
        );
    }

    public CustomCarOrderDto toDto(CustomCarOrder order) {
        return new CustomCarOrderDto(
                order.getId(),
                toDto(order.getClient()),
                toDto(order.getManager()),
                toDto(order.getModel()),
                toDto(order.getConfiguration()),
                order.getStatus(),
                order.getTotalPrice()
        );
    }

    public TestDriveRequestDto toDto(TestDriveRequest request) {
        return new TestDriveRequestDto(
                request.getId(),
                toDto(request.getCar()),
                request.getStartTime(),
                toDto(request.getClient())
        );
    }
}
