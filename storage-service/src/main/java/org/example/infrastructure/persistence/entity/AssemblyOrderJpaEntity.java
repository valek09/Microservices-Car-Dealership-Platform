package org.example.infrastructure.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.domain.entities.AssemblyOrderStatus;
import org.example.events.OrderType;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "assembly_orders")
@Getter
@Setter
@NoArgsConstructor
public class AssemblyOrderJpaEntity extends BaseJpaEntity {

    @Column(nullable = false)
    private UUID sourceOrderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType sourceOrderType;

    private UUID carId;

    private UUID modelId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "assembly_order_components", joinColumns = @JoinColumn(name = "assembly_order_id"))
    @Column(name = "component_id", nullable = false)
    private Set<UUID> componentIds = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_worker_id", nullable = false)
    private UserJpaEntity warehouseWorker;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssemblyOrderStatus status;
}
