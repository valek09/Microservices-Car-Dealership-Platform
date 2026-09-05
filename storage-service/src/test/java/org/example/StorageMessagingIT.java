package org.example;

import org.example.domain.entities.AssemblyOrder;
import org.example.domain.entities.AssemblyOrderStatus;
import org.example.domain.entities.Car;
import org.example.domain.entities.enums.CarStatus;
import org.example.domain.repository.AssemblyOrderRepository;
import org.example.domain.repository.CarRepository;
import org.example.domain.repository.ComponentStockRepository;
import org.example.events.OrderApprovedEvent;
import org.example.events.OrderRejectedEvent;
import org.example.events.OrderSentForApprovalEvent;
import org.example.events.OrderType;
import org.example.infrastructure.messaging.MessagingConstants;
import org.example.infrastructure.persistence.dao.OutboxEventJpaDao;
import org.example.infrastructure.persistence.dao.ProcessedMessageJpaDao;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class StorageMessagingIT extends AbstractIntegrationTest {

    private static final UUID TEMPLATE_CAR_ID = UUID.fromString("d1000000-0000-0000-0000-000000000001");
    private static final UUID CAMRY_MODEL_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID CAMRY_ENGINE_COMPONENT_ID = UUID.fromString("c1000000-0000-0000-0000-000000000001");
    private static final UUID CAMRY_MULTIMEDIA_COMPONENT_ID = UUID.fromString("c1000000-0000-0000-0000-000000000002");
    private static final UUID CAMRY_INTERIOR_COMPONENT_ID = UUID.fromString("c1000000-0000-0000-0000-000000000003");

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AssemblyOrderRepository assemblyOrderRepository;

    @Autowired
    private OutboxEventJpaDao outboxEventJpaDao;

    @Autowired
    private ProcessedMessageJpaDao processedMessageJpaDao;

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private ComponentStockRepository componentStockRepository;

    @Test
    void orderSentMessageCreatesAssemblyOrderAndApprovedEventInOutbox() {
        UUID messageId = UUID.randomUUID();
        UUID sourceOrderId = UUID.randomUUID();
        Car availableCar = createCarWithStatus(CarStatus.AVAILABLE);

        rabbitTemplate.convertAndSend(
                MessagingConstants.EXCHANGE,
                MessagingConstants.ORDER_SENT_ROUTING_KEY,
                new OrderSentForApprovalEvent(
                        messageId,
                        sourceOrderId,
                        OrderType.IN_STOCK,
                        availableCar.getId(),
                        null,
                        Set.of(),
                        "test-trace-id",
                        Instant.now()
                )
        );

        waitUntil(() -> assemblyOrderRepository.findAll().stream()
                .anyMatch(order -> order.getSourceOrderId().equals(sourceOrderId)));

        AssemblyOrder assemblyOrder = assemblyOrderRepository.findAll().stream()
                .filter(order -> order.getSourceOrderId().equals(sourceOrderId))
                .findFirst()
                .orElseThrow();

        waitUntil(() -> carRepository.findById(availableCar.getId())
                .map(car -> car.getStatus() == CarStatus.RESERVED)
                .orElse(false));

        assertThat(assemblyOrder.getStatus()).isEqualTo(AssemblyOrderStatus.ASSEMBLED);
        assertThat(carRepository.findById(availableCar.getId()).orElseThrow().getStatus()).isEqualTo(CarStatus.RESERVED);

        var matchingEvents = outboxEventJpaDao.findTop100ByPublishedFalseOrderByCreatedAtAsc().stream()
                .filter(event -> event.getRoutingKey().equals(MessagingConstants.ORDER_APPROVED_ROUTING_KEY))
                .filter(event -> event.getPayload().contains(sourceOrderId.toString()))
                .toList();

        assertThat(matchingEvents).hasSize(1);
        assertThat(matchingEvents.getFirst().getEventType()).isEqualTo(OrderApprovedEvent.class.getName());
        assertThat(processedMessageJpaDao.existsById(messageId)).isTrue();
    }

    @Test
    void orderSentMessageWithMissingCarCreatesFailedAssemblyOrderAndRejectedEventInOutbox() {
        UUID messageId = UUID.randomUUID();
        UUID sourceOrderId = UUID.randomUUID();

        rabbitTemplate.convertAndSend(
                MessagingConstants.EXCHANGE,
                MessagingConstants.ORDER_SENT_ROUTING_KEY,
                new OrderSentForApprovalEvent(
                        messageId,
                        sourceOrderId,
                        OrderType.IN_STOCK,
                        UUID.randomUUID(),
                        null,
                        Set.of(),
                        "test-trace-id",
                        Instant.now()
                )
        );

        waitUntil(() -> assemblyOrderRepository.findAll().stream()
                .anyMatch(order -> order.getSourceOrderId().equals(sourceOrderId)));

        AssemblyOrder assemblyOrder = assemblyOrderRepository.findAll().stream()
                .filter(order -> order.getSourceOrderId().equals(sourceOrderId))
                .findFirst()
                .orElseThrow();

        assertThat(assemblyOrder.getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);

        var matchingEvents = outboxEventJpaDao.findTop100ByPublishedFalseOrderByCreatedAtAsc().stream()
                .filter(event -> event.getRoutingKey().equals(MessagingConstants.ORDER_REJECTED_ROUTING_KEY))
                .filter(event -> event.getPayload().contains(sourceOrderId.toString()))
                .toList();

        assertThat(matchingEvents).hasSize(1);
        assertThat(matchingEvents.getFirst().getEventType()).isEqualTo(OrderRejectedEvent.class.getName());
        assertThat(processedMessageJpaDao.existsById(messageId)).isTrue();
    }

    @Test
    void orderSentMessageWithReservedCarCreatesFailedAssemblyOrderAndRejectedEventInOutbox() {
        UUID messageId = UUID.randomUUID();
        UUID sourceOrderId = UUID.randomUUID();
        Car reservedCar = createCarWithStatus(CarStatus.RESERVED);

        rabbitTemplate.convertAndSend(
                MessagingConstants.EXCHANGE,
                MessagingConstants.ORDER_SENT_ROUTING_KEY,
                new OrderSentForApprovalEvent(
                        messageId,
                        sourceOrderId,
                        OrderType.IN_STOCK,
                        reservedCar.getId(),
                        null,
                        Set.of(),
                        "test-trace-id",
                        Instant.now()
                )
        );

        waitUntil(() -> assemblyOrderRepository.findAll().stream()
                .anyMatch(order -> order.getSourceOrderId().equals(sourceOrderId)));

        AssemblyOrder assemblyOrder = assemblyOrderRepository.findAll().stream()
                .filter(order -> order.getSourceOrderId().equals(sourceOrderId))
                .findFirst()
                .orElseThrow();

        assertThat(assemblyOrder.getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);
    }

    @Test
    void customOrderReservesComponentStockAndCreatesApprovedEventInOutbox() {
        UUID messageId = UUID.randomUUID();
        UUID sourceOrderId = UUID.randomUUID();

        int initialAvailable = componentStockRepository.findByComponentId(CAMRY_ENGINE_COMPONENT_ID)
                .orElseThrow()
                .getAvailableQuantity();

        rabbitTemplate.convertAndSend(
                MessagingConstants.EXCHANGE,
                MessagingConstants.ORDER_SENT_ROUTING_KEY,
                new OrderSentForApprovalEvent(
                        messageId,
                        sourceOrderId,
                        OrderType.CUSTOM,
                        null,
                        CAMRY_MODEL_ID,
                        Set.of(CAMRY_ENGINE_COMPONENT_ID, CAMRY_MULTIMEDIA_COMPONENT_ID, CAMRY_INTERIOR_COMPONENT_ID),
                        "test-trace-id",
                        Instant.now()
                )
        );

        waitUntil(() -> assemblyOrderRepository.findAll().stream()
                .anyMatch(order -> order.getSourceOrderId().equals(sourceOrderId)));
        waitUntil(() -> componentStockRepository.findByComponentId(CAMRY_ENGINE_COMPONENT_ID)
                .map(stock -> stock.getAvailableQuantity() == initialAvailable - 1)
                .orElse(false));

        AssemblyOrder assemblyOrder = assemblyOrderRepository.findAll().stream()
                .filter(order -> order.getSourceOrderId().equals(sourceOrderId))
                .findFirst()
                .orElseThrow();

        assertThat(assemblyOrder.getStatus()).isEqualTo(AssemblyOrderStatus.ASSEMBLED);
        var updatedStock = componentStockRepository.findByComponentId(CAMRY_ENGINE_COMPONENT_ID).orElseThrow();
        assertThat(updatedStock.getAvailableQuantity()).isEqualTo(initialAvailable - 1);
        assertThat(updatedStock.getReservedQuantity()).isEqualTo(1);

        var matchingEvents = outboxEventJpaDao.findTop100ByPublishedFalseOrderByCreatedAtAsc().stream()
                .filter(event -> event.getRoutingKey().equals(MessagingConstants.ORDER_APPROVED_ROUTING_KEY))
                .filter(event -> event.getPayload().contains(sourceOrderId.toString()))
                .toList();

        assertThat(matchingEvents).isNotEmpty();
        assertThat(processedMessageJpaDao.existsById(messageId)).isTrue();
    }

    @Test
    void customOrderWithMissingComponentStockCreatesFailedAssemblyOrder() {
        UUID messageId = UUID.randomUUID();
        UUID sourceOrderId = UUID.randomUUID();

        rabbitTemplate.convertAndSend(
                MessagingConstants.EXCHANGE,
                MessagingConstants.ORDER_SENT_ROUTING_KEY,
                new OrderSentForApprovalEvent(
                        messageId,
                        sourceOrderId,
                        OrderType.CUSTOM,
                        null,
                        CAMRY_MODEL_ID,
                        Set.of(CAMRY_ENGINE_COMPONENT_ID, UUID.randomUUID()),
                        "test-trace-id",
                        Instant.now()
                )
        );

        waitUntil(() -> assemblyOrderRepository.findAll().stream()
                .anyMatch(order -> order.getSourceOrderId().equals(sourceOrderId)));

        AssemblyOrder assemblyOrder = assemblyOrderRepository.findAll().stream()
                .filter(order -> order.getSourceOrderId().equals(sourceOrderId))
                .findFirst()
                .orElseThrow();

        assertThat(assemblyOrder.getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);
    }

    private Car createCarWithStatus(CarStatus status) {
        Car templateCar = carRepository.findById(TEMPLATE_CAR_ID).orElseThrow();
        return carRepository.save(new Car(
                UUID.randomUUID(),
                "VINTEST" + UUID.randomUUID().toString().replace("-", "").substring(0, 10),
                templateCar.getPrice(),
                templateCar.getColor(),
                templateCar.getModel(),
                templateCar.getInstalledComponents(),
                status
        ));
    }
}
