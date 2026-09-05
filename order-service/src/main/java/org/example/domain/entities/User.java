package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.entities.enums.Role;
import org.example.domain.exception.DomainValidationException;

import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public final class User {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final String keycloakSubject;
    private final String fullName;
    private final Role role;

    public User(UUID id, String fullName, Role role) {
        this(id, null, fullName, role);
    }

    public User(UUID id, String keycloakSubject, String fullName, Role role) {

        if (id == null)
            throw new DomainValidationException("id is null");

        if (keycloakSubject != null && keycloakSubject.isBlank())
            throw new DomainValidationException("keycloak subject is blank");

        if (fullName == null || fullName.isBlank())
            throw new DomainValidationException("name is blank");

        if (role == null)
            throw new DomainValidationException("role is null");

        this.id = id;
        this.keycloakSubject = keycloakSubject;
        this.fullName = fullName;
        this.role = role;
    }

    public boolean is(Role r) {
        return this.role == r;
    }
    public boolean isClient() { return this.role == Role.USER; }
    public boolean isManager() { return this.role == Role.MANAGER; }
    public boolean isSystemAdmin() { return this.role == Role.ADMIN; }
    public boolean isWarehouseAdmin() { return this.role == Role.WAREHOUSE_ADMIN; }
}
