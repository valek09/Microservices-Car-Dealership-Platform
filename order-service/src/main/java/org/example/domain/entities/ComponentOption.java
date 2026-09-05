package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.entities.enums.ComponentType;
import org.example.domain.exception.DomainValidationException;

import java.util.Set;
import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public final class ComponentOption {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final ComponentType type;
    private final String name;
    private final int surcharge;
    private final Set<UUID> compatibleModelIds;

    public ComponentOption(UUID id,
                           ComponentType type,
                           String name,
                           int surcharge,
                           Set<UUID> compatibleModelIds) {

        if (id == null) {
            throw new DomainValidationException("ComponentOption id is null");
        }
        if (type == null) {
            throw new DomainValidationException("Component type is null");
        }
        if (name == null || name.isBlank()) {
            throw new DomainValidationException("Component name is blank");
        }
        if (compatibleModelIds == null || compatibleModelIds.isEmpty()) {
            throw new DomainValidationException("Compatible model ids are empty");
        }

        this.id = id;
        this.type = type;
        this.name = name;
        this.surcharge = surcharge;
        this.compatibleModelIds = compatibleModelIds;
    }

    public boolean isCompatibleWith(CarModel model) {
        return compatibleModelIds.contains(model.getId());
    }
}
