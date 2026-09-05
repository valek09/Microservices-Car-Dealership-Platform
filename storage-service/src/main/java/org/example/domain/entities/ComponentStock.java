package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exception.DomainValidationException;

import java.time.Instant;
import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public final class ComponentStock {

    @EqualsAndHashCode.Include
    private final UUID componentId;
    private final Instant createdAt;
    private Instant updatedAt;
    private int availableQuantity;
    private int reservedQuantity;
    private boolean removed;

    public ComponentStock(UUID componentId,
                          Instant createdAt,
                          Instant updatedAt,
                          int availableQuantity,
                          int reservedQuantity,
                          boolean removed) {
        if (componentId == null) {
            throw new DomainValidationException("Component stock id is null");
        }
        if (availableQuantity < 0) {
            throw new DomainValidationException("Available quantity cannot be negative");
        }
        if (reservedQuantity < 0) {
            throw new DomainValidationException("Reserved quantity cannot be negative");
        }

        this.componentId = componentId;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = reservedQuantity;
        this.removed = removed;
    }

    public boolean hasAvailableQuantity(int quantity) {
        validatePositiveQuantity(quantity);
        return availableQuantity >= quantity;
    }

    public void reserve(int quantity) {
        validatePositiveQuantity(quantity);
        if (availableQuantity < quantity) {
            throw new DomainValidationException("Insufficient component stock for component " + componentId);
        }

        availableQuantity -= quantity;
        reservedQuantity += quantity;
        updatedAt = Instant.now();
    }

    private void validatePositiveQuantity(int quantity) {
        if (quantity <= 0) {
            throw new DomainValidationException("Quantity must be positive");
        }
    }
}
