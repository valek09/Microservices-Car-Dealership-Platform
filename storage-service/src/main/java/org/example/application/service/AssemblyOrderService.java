package org.example.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.security.CurrentUserService;
import org.example.domain.entities.AssemblyOrder;
import org.example.domain.entities.AssemblyOrderStatus;
import org.example.domain.entities.Car;
import org.example.domain.entities.ComponentStock;
import org.example.domain.entities.User;
import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.repository.AssemblyOrderRepository;
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.CarRepository;
import org.example.domain.repository.ComponentStockRepository;
import org.example.domain.repository.UserRepository;
import org.example.events.OrderApprovedEvent;
import org.example.events.OrderRejectedEvent;
import org.example.events.OrderSentForApprovalEvent;
import org.example.events.OrderType;
import org.example.infrastructure.messaging.MessagingConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssemblyOrderService {

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final ComponentStockRepository componentStockRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final OutboxEventService outboxEventService;

    @Transactional
    public AssemblyOrder create(UUID sourceOrderId,
                                OrderType sourceOrderType,
                                UUID carId,
                                UUID modelId,
                                Set<UUID> componentIds) {

        AssemblyOrder assemblyOrder = new AssemblyOrder(
                UUID.randomUUID(),
                sourceOrderId,
                sourceOrderType,
                carId,
                modelId,
                componentIds,
                currentUserService.getCurrentUser(),
                Instant.now(),
                Instant.now(),
                AssemblyOrderStatus.CREATED,
                false
        );

        return assemblyOrderRepository.save(assemblyOrder);
    }

    @Transactional(readOnly = true)
    public AssemblyOrder getById(UUID id) {
        return assemblyOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Assembly order not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<AssemblyOrder> listAll() {
        return assemblyOrderRepository.findAll();
    }

    @Transactional
    public AssemblyOrder updateStatus(UUID id, AssemblyOrderStatus status) {
        AssemblyOrder assemblyOrder = getById(id);
        if (status == AssemblyOrderStatus.ASSEMBLED) {
            assemblyOrder.markAssembled();
        } else if (status == AssemblyOrderStatus.FAIL) {
            assemblyOrder.markFailed();
        }
        return assemblyOrderRepository.save(assemblyOrder);
    }

    @Transactional
    public void delete(UUID id) {
        assemblyOrderRepository.deleteById(id);
    }

    @Transactional
    public void processOrderForAssembly(OrderSentForApprovalEvent event) {
        log.info("Received order for assembly. orderId={}, orderType={}, traceId={}",
                event.orderId(), event.orderType(), event.traceId());

        User warehouseWorker = findDefaultWarehouseWorker();
        AssemblyOrder assemblyOrder = new AssemblyOrder(
                UUID.randomUUID(),
                event.orderId(),
                event.orderType(),
                event.carId(),
                event.modelId(),
                event.componentIds(),
                warehouseWorker,
                Instant.now(),
                Instant.now(),
                AssemblyOrderStatus.CREATED,
                false
        );

        boolean approved = reserveStorageResources(event);
        if (approved) {
            assemblyOrder.markAssembled();
        } else {
            assemblyOrder.markFailed();
        }

        AssemblyOrder savedAssemblyOrder = assemblyOrderRepository.save(assemblyOrder);

        if (approved) {
            log.info("Assembly approved. assemblyOrderId={}, orderId={}, traceId={}",
                    savedAssemblyOrder.getId(), event.orderId(), event.traceId());
            outboxEventService.save(
                    UUID.randomUUID(),
                    MessagingConstants.ORDER_APPROVED_ROUTING_KEY,
                    new OrderApprovedEvent(
                            UUID.randomUUID(),
                            event.orderId(),
                            event.orderType(),
                            savedAssemblyOrder.getId(),
                            event.traceId(),
                            Instant.now()
                    )
            );
            return;
        }

        log.info("Assembly rejected. assemblyOrderId={}, orderId={}, traceId={}",
                savedAssemblyOrder.getId(), event.orderId(), event.traceId());
        outboxEventService.save(
                UUID.randomUUID(),
                MessagingConstants.ORDER_REJECTED_ROUTING_KEY,
                new OrderRejectedEvent(
                        UUID.randomUUID(),
                        event.orderId(),
                        event.orderType(),
                        savedAssemblyOrder.getId(),
                        "Required car or components are not available in storage service",
                        event.traceId(),
                        Instant.now()
                )
        );
    }

    private boolean reserveStorageResources(OrderSentForApprovalEvent event) {
        if (event.orderType() == OrderType.IN_STOCK) {
            return reserveCar(event.carId());
        }

        return reserveComponents(event.modelId(), event.componentIds());
    }

    private boolean reserveCar(UUID carId) {
        if (carId == null) {
            return false;
        }

        Car car = carRepository.findById(carId).orElse(null);
        if (car == null || !car.isAvailable()) {
            return false;
        }

        car.reserve();
        carRepository.save(car);
        return true;
    }

    private boolean reserveComponents(UUID modelId, Set<UUID> componentIds) {
        if (modelId == null || carModelRepository.findById(modelId).isEmpty()) {
            return false;
        }

        List<ComponentStock> componentStocks = componentStockRepository.findAllByComponentIds(componentIds);
        if (componentStocks.size() != componentIds.size()) {
            return false;
        }

        Map<UUID, ComponentStock> stocksByComponentId = componentStocks.stream()
                .collect(Collectors.toMap(ComponentStock::getComponentId, Function.identity()));

        for (UUID componentId : componentIds) {
            ComponentStock componentStock = stocksByComponentId.get(componentId);
            if (componentStock == null || !componentStock.hasAvailableQuantity(1)) {
                return false;
            }
        }

        for (ComponentStock componentStock : componentStocks) {
            componentStock.reserve(1);
            componentStockRepository.save(componentStock);
        }

        return true;
    }

    private User findDefaultWarehouseWorker() {
        return userRepository.findAll().stream()
                .filter(user -> user.isWarehouseAdmin() || user.isSystemAdmin())
                .findFirst()
                .orElseThrow(() -> new DomainValidationException("No warehouse employee available"));
    }
}
