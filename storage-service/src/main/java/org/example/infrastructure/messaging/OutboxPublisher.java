package org.example.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.service.OutboxEventService;
import org.example.events.CorrelatedOrderEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventService outboxEventService;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay-ms:3000}")
    @Transactional
    public void publishPendingEvents() {
        for (var event : outboxEventService.findPendingBatch()) {
            Object payload = outboxEventService.deserialize(event);
            logPublishedEvent(event.getEventType(), event.getRoutingKey(), payload);
            rabbitTemplate.convertAndSend(MessagingConstants.EXCHANGE, event.getRoutingKey(), payload);
            outboxEventService.markPublished(event);
        }
    }

    private void logPublishedEvent(String eventType, String routingKey, Object payload) {
        if (payload instanceof CorrelatedOrderEvent correlatedEvent) {
            log.info("Publishing outbox event. eventType={}, routingKey={}, eventId={}, orderId={}, traceId={}",
                    eventType, routingKey, correlatedEvent.eventId(), correlatedEvent.orderId(), correlatedEvent.traceId());
            return;
        }

        log.info("Publishing outbox event. eventType={}, routingKey={}", eventType, routingKey);
    }
}
