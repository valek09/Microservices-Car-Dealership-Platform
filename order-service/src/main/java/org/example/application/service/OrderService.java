package org.example.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.security.CurrentUserService;
import org.example.domain.entities.Car;
import org.example.domain.entities.InStockCarOrder;
import org.example.domain.entities.User;
import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.repository.CarRepository;
import org.example.domain.repository.OrderRepository;
import org.example.domain.repository.UserRepository;
import org.example.events.OrderSentForApprovalEvent;
import org.example.events.OrderType;
import org.example.infrastructure.messaging.MessagingConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final CurrentUserService currentUserService;
    private final OutboxEventService outboxEventService;

    @Transactional
    public InStockCarOrder create(UUID carId) {
        User client = currentUserService.getCurrentUser();
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found: " + carId));

        User manager = userRepository.findAll().stream()
                .filter(User::isManager)
                .findAny()
                .orElseThrow(() -> new DomainValidationException("No managers available"));

        InStockCarOrder order = new InStockCarOrder(
                UUID.randomUUID(),
                client,
                manager,
                car
        );

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public InStockCarOrder getById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
    }

    @Transactional(readOnly = true)
    public List<InStockCarOrder> listAll() {
        return orderRepository.findAll();
    }

    @Transactional
    public InStockCarOrder approveByManager(UUID orderId) {
        InStockCarOrder order = getById(orderId);
        order.approveByManager();
        return orderRepository.save(order);
    }

    @Transactional
    public InStockCarOrder markWaitingPayment(UUID orderId) {
        InStockCarOrder order = getById(orderId);
        order.markWaitingPayment();
        return orderRepository.save(order);
    }

    @Transactional
    public InStockCarOrder markPaid(UUID orderId) {
        InStockCarOrder order = getById(orderId);
        order.markPaid();
        InStockCarOrder savedOrder = orderRepository.save(order);
        String traceId = UUID.randomUUID().toString();
        log.info("Order marked as paid and queued for storage approval. orderId={}, orderType={}, traceId={}",
                savedOrder.getId(), OrderType.IN_STOCK, traceId);
        outboxEventService.save(
                UUID.randomUUID(),
                MessagingConstants.ORDER_SENT_ROUTING_KEY,
                new OrderSentForApprovalEvent(
                        UUID.randomUUID(),
                        savedOrder.getId(),
                        OrderType.IN_STOCK,
                        savedOrder.getCar().getId(),
                        null,
                        null,
                        traceId,
                        Instant.now()
                )
        );
        return savedOrder;
    }

    @Transactional
    public InStockCarOrder markReadyForPickup(UUID orderId) {
        InStockCarOrder order = getById(orderId);
        order.markReadyForPickup();
        return orderRepository.save(order);
    }

    @Transactional
    public InStockCarOrder complete(UUID orderId) {
        InStockCarOrder order = getById(orderId);
        order.complete();
        return orderRepository.save(order);
    }

    @Transactional
    public InStockCarOrder cancel(UUID orderId) {
        InStockCarOrder order = getById(orderId);
        order.cancel();
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<InStockCarOrder> findByClient(UUID clientId) {
        return orderRepository.findAll().stream()
                .filter(order -> order.getClient().getId().equals(clientId))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InStockCarOrder> findByManager(UUID managerId) {
        return orderRepository.findAll().stream()
                .filter(order -> order.getManager().getId().equals(managerId))
                .toList();
    }

    @Transactional
    public InStockCarOrder markReadyForPickupFromStorage(UUID orderId) {
        return markReadyForPickup(orderId);
    }

    @Transactional
    public InStockCarOrder cancelFromStorage(UUID orderId) {
        return cancel(orderId);
    }
}
