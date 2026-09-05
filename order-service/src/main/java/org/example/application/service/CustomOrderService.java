package org.example.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.security.CurrentUserService;
import org.example.domain.entities.CarConfiguration;
import org.example.domain.entities.CarModel;
import org.example.domain.entities.CustomCarOrder;
import org.example.domain.entities.User;
import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.repository.CustomOrderRepository;
import org.example.domain.repository.UserRepository;
import org.example.events.OrderSentForApprovalEvent;
import org.example.events.OrderType;
import org.example.infrastructure.messaging.MessagingConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomOrderService {

    private final CustomOrderRepository customOrderRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final OutboxEventService outboxEventService;

    @Transactional
    public CustomCarOrder create(CarModel model,
                                 CarConfiguration configuration) {

        User client = currentUserService.getCurrentUser();
        User manager = userRepository.findAll().stream()
                .filter(User::isManager)
                .findAny()
                .orElseThrow(() -> new DomainValidationException("No managers available"));

        CustomCarOrder order = new CustomCarOrder(
                UUID.randomUUID(),
                client,
                manager,
                model,
                configuration
        );

        return customOrderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public CustomCarOrder getById(UUID orderId) {
        return customOrderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Custom order not found: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<CustomCarOrder> listAll() {
        return customOrderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<CustomCarOrder> findByClient(UUID clientId) {
        return customOrderRepository.findAll().stream()
                .filter(order -> order.getClient().getId().equals(clientId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomCarOrder> findByManager(UUID managerId) {
        return customOrderRepository.findAll().stream()
                .filter(order -> order.getManager().getId().equals(managerId))
                .toList();
    }

    @Transactional
    public CustomCarOrder approveByWarehouse(UUID orderId) {
        CustomCarOrder order = getById(orderId);
        order.approveByWarehouse();
        return customOrderRepository.save(order);
    }

    @Transactional
    public CustomCarOrder markWaitingPayment(UUID orderId) {
        CustomCarOrder order = getById(orderId);
        order.markWaitingPayment();
        return customOrderRepository.save(order);
    }

    @Transactional
    public CustomCarOrder markPaid(UUID orderId) {
        CustomCarOrder order = getById(orderId);
        order.markPaid();
        CustomCarOrder savedOrder = customOrderRepository.save(order);
        Set<UUID> componentIds = savedOrder.getConfiguration().getSelectedComponents()
                .values()
                .stream()
                .map(component -> component.getId())
                .collect(java.util.stream.Collectors.toSet());
        String traceId = UUID.randomUUID().toString();
        log.info("Custom order marked as paid and queued for storage approval. orderId={}, orderType={}, traceId={}",
                savedOrder.getId(), OrderType.CUSTOM, traceId);
        outboxEventService.save(
                UUID.randomUUID(),
                MessagingConstants.ORDER_SENT_ROUTING_KEY,
                new OrderSentForApprovalEvent(
                        UUID.randomUUID(),
                        savedOrder.getId(),
                        OrderType.CUSTOM,
                        null,
                        savedOrder.getModel().getId(),
                        componentIds,
                        traceId,
                        Instant.now()
                )
        );
        return savedOrder;
    }

    @Transactional
    public CustomCarOrder complete(UUID orderId) {
        CustomCarOrder order = getById(orderId);
        order.complete();
        return customOrderRepository.save(order);
    }

    @Transactional
    public CustomCarOrder cancel(UUID orderId) {
        CustomCarOrder order = getById(orderId);
        order.cancel();
        return customOrderRepository.save(order);
    }

    @Transactional
    public CustomCarOrder markReadyForPickupFromStorage(UUID orderId) {
        CustomCarOrder order = getById(orderId);
        order.markReadyForPickup();
        return customOrderRepository.save(order);
    }

    @Transactional
    public CustomCarOrder cancelFromStorage(UUID orderId) {
        return cancel(orderId);
    }
}
