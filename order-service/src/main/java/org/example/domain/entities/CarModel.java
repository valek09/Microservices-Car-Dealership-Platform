package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.entities.enums.*;
import org.example.domain.exception.DomainValidationException;

import java.util.Set;
import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public final class CarModel {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final String name;
    private final int basePrice;
    private final double enginePower;
    private final double engineVolume;
    private final BodyType bodyType;
    private final CarBrand brand;
    private final DriveType driveType;
    private final FuelType fuelType;
    private final TransmissionType transmissionType;
    private final Set<ComponentOption> baseComponents;

    public CarModel(UUID id,
                    String name,
                    int basePrice,
                    double enginePower,
                    double engineVolume,
                    BodyType bodyType,
                    CarBrand brand,
                    DriveType driveType,
                    FuelType fuelType,
                    TransmissionType transmissionType,
                    Set<ComponentOption> baseComponents) {

        if (id == null) throw new DomainValidationException("CarModel id is null");
        if (name == null || name.isBlank()) throw new DomainValidationException("CarModel name is blank");
        if (basePrice <= 0) throw new DomainValidationException("Base price must be positive");
        if (enginePower <= 0) throw new DomainValidationException("Engine power must be positive");
        if (engineVolume <= 0) throw new DomainValidationException("Engine volume must be positive");
        if (bodyType == null) throw new DomainValidationException("Body type is null");
        if (brand == null) throw new DomainValidationException("Brand is null");
        if (driveType == null) throw new DomainValidationException("Drive type is null");
        if (fuelType == null) throw new DomainValidationException("Fuel type is null");
        if (transmissionType == null) throw new DomainValidationException("Transmission type is null");
        if (baseComponents == null) throw new DomainValidationException("Base components are null");

        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
        this.enginePower = enginePower;
        this.engineVolume = engineVolume;
        this.bodyType = bodyType;
        this.brand = brand;
        this.driveType = driveType;
        this.fuelType = fuelType;
        this.transmissionType = transmissionType;
        this.baseComponents = baseComponents;
    }
}
