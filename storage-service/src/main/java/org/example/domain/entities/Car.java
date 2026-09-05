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
public final class Car {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final String vin;
    private final int price;

    private final String color;
    private final CarModel model;

    private final Set<ComponentOption> installedComponents;

    private CarStatus status;

    public Car(UUID id,
               String vin,
               int price,
               String color,
               CarModel model,
               Set<ComponentOption> installedComponents,
               CarStatus status) {

        if (id == null) {
            throw new DomainValidationException("Car id is null");
        }
        if (vin == null || vin.isBlank()) {
            throw new DomainValidationException("VIN is blank");
        }
        if (price <= 0) {
            throw new DomainValidationException("Car price must be positive");
        }
        if (color == null || color.isBlank()) {
            throw new DomainValidationException("Color is blank");
        }
        if (model == null) {
            throw new DomainValidationException("Car model is null");
        }
        if (installedComponents == null) {
            throw new DomainValidationException("Installed components are null");
        }
        if (status == null) {
            throw new DomainValidationException("Car status is null");
        }

        this.id = id;
        this.vin = vin;
        this.price = price;
        this.color = color;
        this.model = model;
        this.installedComponents = installedComponents;
        this.status = status;
    }

    public Set<ComponentOption> getInstalledComponents() {
        return installedComponents != null
                ? installedComponents
                : model.getBaseComponents();
    }

    public boolean isAvailable() {
        return status == CarStatus.AVAILABLE;
    }

    public void reserve() {
        if (status != CarStatus.AVAILABLE) {
            throw new DomainValidationException("Only available car can be reserved");
        }
        status = CarStatus.RESERVED;
    }
}
