package org.example.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.entities.enums.CustomOrderStatus;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "custom_car_orders")
@Getter
@Setter
@NoArgsConstructor
public class CustomCarOrderJpaEntity extends BaseJpaEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private UserJpaEntity client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private UserJpaEntity manager;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", nullable = false)
    private CarModelJpaEntity model;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "custom_order_selected_components",
            joinColumns = @JoinColumn(name = "custom_order_id"),
            inverseJoinColumns = @JoinColumn(name = "component_id")
    )
    private Set<ComponentOptionJpaEntity> selectedComponents = new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomOrderStatus status;
}
