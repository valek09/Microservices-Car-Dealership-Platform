package org.example;

import org.example.application.service.OrderService;
import org.example.domain.entities.InStockCarOrder;
import org.example.domain.entities.enums.OrderStatus;
import org.example.domain.repository.CarRepository;
import org.example.domain.repository.OrderRepository;
import org.example.domain.repository.UserRepository;
import org.example.events.OrderApprovedEvent;
import org.example.events.OrderRejectedEvent;
import org.example.events.OrderSentForApprovalEvent;
import org.example.events.OrderType;
import org.example.infrastructure.messaging.MessagingConstants;
import org.example.infrastructure.persistence.dao.OutboxEventJpaDao;
import org.example.infrastructure.persistence.dao.ProcessedMessageJpaDao;
import org.example.infrastructure.persistence.entity.OutboxEventJpaEntity;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class OrderMessagingIT extends AbstractIntegrationTest {

    private static final UUID CLIENT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID MANAGER_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID AVAILABLE_CAR_ID = UUID.fromString("d1000000-0000-0000-0000-000000000001");

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private OutboxEventJpaDao outboxEventJpaDao;

    @Autowired
    private ProcessedMessageJpaDao processedMessageJpaDao;

    @Test
    void markPaidStoresOrderSentEventInOutbox() {
        InStockCarOrder order = createWaitingPaymentOrder();

        InStockCarOrder savedOrder = orderService.markPaid(order.getId());

        assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.PAID);

        List<OutboxEventJpaEntity> matchingEvents = outboxEventJpaDao.findTop100ByPublishedFalseOrderByCreatedAtAsc().stream()
                .filter(event -> event.getRoutingKey().equals(MessagingConstants.ORDER_SENT_ROUTING_KEY))
                .filter(event -> event.getPayload().contains(savedOrder.getId().toString()))
                .toList();

        assertThat(matchingEvents).hasSize(1);
        assertThat(matchingEvents.getFirst().getEventType()).isEqualTo(OrderSentForApprovalEvent.class.getName());
    }

    @Test
    void approvedMessageMarksPaidOrderAsReadyForPickup() {
        InStockCarOrder order = createPaidOrder();
        UUID eventId = UUID.randomUUID();

        rabbitTemplate.convertAndSend(
                MessagingConstants.EXCHANGE,
                MessagingConstants.ORDER_APPROVED_ROUTING_KEY,
                new OrderApprovedEvent(
                        eventId,
                        order.getId(),
                        OrderType.IN_STOCK,
                        UUID.randomUUID(),
                        "test-trace-id",
                        Instant.now()
                )
        );

        waitUntil(() -> orderRepository.findById(order.getId())
                .map(savedOrder -> savedOrder.getStatus() == OrderStatus.READY_FOR_PICKUP)
                .orElse(false));

        assertThat(processedMessageJpaDao.existsById(eventId)).isTrue();
    }

    @Test
    void rejectedMessageCancelsPaidOrder() {
        InStockCarOrder order = createPaidOrder();
        UUID eventId = UUID.randomUUID();

        rabbitTemplate.convertAndSend(
                MessagingConstants.EXCHANGE,
                MessagingConstants.ORDER_REJECTED_ROUTING_KEY,
                new OrderRejectedEvent(
                        eventId,
                        order.getId(),
                        OrderType.IN_STOCK,
                        UUID.randomUUID(),
                        "missing stock",
                        "test-trace-id",
                        Instant.now()
                )
        );

        waitUntil(() -> orderRepository.findById(order.getId())
                .map(savedOrder -> savedOrder.getStatus() == OrderStatus.CANCELLED)
                .orElse(false));

        assertThat(processedMessageJpaDao.existsById(eventId)).isTrue();
    }

    private InStockCarOrder createWaitingPaymentOrder() {
        var client = userRepository.findById(CLIENT_ID).orElseThrow();
        var manager = userRepository.findById(MANAGER_ID).orElseThrow();
        var car = carRepository.findById(AVAILABLE_CAR_ID).orElseThrow();

        InStockCarOrder order = new InStockCarOrder(UUID.randomUUID(), client, manager, car);
        order.approveByManager();
        order.markWaitingPayment();
        return orderRepository.save(order);
    }

    private InStockCarOrder createPaidOrder() {
        InStockCarOrder order = createWaitingPaymentOrder();
        order.markPaid();
        return orderRepository.save(order);
    }
}
