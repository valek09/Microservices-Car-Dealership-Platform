package org.example.infrastructure.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.entities.enums.ComponentType;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "component_options")
@Getter
@Setter
@NoArgsConstructor
public class ComponentOptionJpaEntity extends BaseJpaEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComponentType type;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int surcharge;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "component_compatible_models",
            joinColumns = @JoinColumn(name = "component_id"),
            inverseJoinColumns = @JoinColumn(name = "model_id")
    )
    private Set<CarModelJpaEntity> compatibleModels = new HashSet<>();
}
