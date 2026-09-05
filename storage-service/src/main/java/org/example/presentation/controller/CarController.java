package org.example.presentation.controller;

import org.example.application.service.CarService;
import org.example.domain.filter.CarFilter;
import org.example.presentation.dto.CarDto;
import org.example.presentation.mapper.ApiMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cars")
@PreAuthorize("hasAnyRole('USER', 'MANAGER', 'WAREHOUSE_ADMIN', 'ADMIN')")
public class CarController {

    private final CarService carService;
    private final ApiMapper apiMapper;

    public CarController(CarService carService, ApiMapper apiMapper) {
        this.carService = carService;
        this.apiMapper = apiMapper;
    }

    @GetMapping
    public List<CarDto> listAll() {
        return carService.listAll().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public CarDto getById(@PathVariable UUID id) {
        return apiMapper.toDto(carService.getById(id));
    }

    @GetMapping("/available")
    public List<CarDto> listAvailable() {
        return carService.listAvailable().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/filter")
    public List<CarDto> filter(
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) org.example.domain.entities.enums.CarBrand brand,
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) org.example.domain.entities.enums.BodyType bodyType,
            @RequestParam(required = false) org.example.domain.entities.enums.FuelType fuelType,
            @RequestParam(required = false) Double minEnginePower,
            @RequestParam(required = false) Double maxEnginePower,
            @RequestParam(required = false) Double minEngineVolume,
            @RequestParam(required = false) Double maxEngineVolume,
            @RequestParam(required = false) org.example.domain.entities.enums.TransmissionType transmissionType,
            @RequestParam(required = false) org.example.domain.entities.enums.DriveType driveType,
            @RequestParam(required = false) String color
    ) {
        CarFilter filter = CarFilter.builder()
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .brand(brand)
                .modelName(modelName)
                .bodyType(bodyType)
                .fuelType(fuelType)
                .minEnginePower(minEnginePower)
                .maxEnginePower(maxEnginePower)
                .minEngineVolume(minEngineVolume)
                .maxEngineVolume(maxEngineVolume)
                .transmissionType(transmissionType)
                .driveType(driveType)
                .color(color)
                .build();

        return carService.filter(filter).stream().map(apiMapper::toDto).toList();
    }
}
