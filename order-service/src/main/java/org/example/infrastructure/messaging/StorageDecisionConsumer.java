package org.example.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.service.CustomOrderService;
import org.example.application.service.OrderService;
import org.example.application.service.ProcessedMessageService;
import org.example.events.OrderApprovedEvent;
import org.example.events.OrderRejectedEvent;
import org.example.events.OrderType;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageDecisionConsumer {

    private final OrderService orderService;
    private final CustomOrderService customOrderService;
    private final ProcessedMessageService processedMessageService;

    @RabbitListener(queues = MessagingConstants.ORDER_APPROVED_QUEUE)
    @Transactional
    public void onApproved(OrderApprovedEvent event) {
        if (processedMessageService.isProcessed(event.eventId())) {
            return;
        }

        log.info("Received storage approval. orderId={}, assemblyOrderId={}, orderType={}, traceId={}",
                event.orderId(), event.assemblyOrderId(), event.orderType(), event.traceId());
        if (event.orderType() == OrderType.IN_STOCK) {
            orderService.markReadyForPickupFromStorage(event.orderId());
        } else {
            customOrderService.markReadyForPickupFromStorage(event.orderId());
        }

        log.info("Order marked ready for pickup from storage result. orderId={}, traceId={}",
                event.orderId(), event.traceId());
        processedMessageService.markProcessed(event.eventId());
    }

    @RabbitListener(queues = MessagingConstants.ORDER_REJECTED_QUEUE)
    @Transactional
    public void onRejected(OrderRejectedEvent event) {
        if (processedMessageService.isProcessed(event.eventId())) {
            return;
        }

        log.info("Received storage rejection. orderId={}, assemblyOrderId={}, orderType={}, traceId={}, reason={}",
                event.orderId(), event.assemblyOrderId(), event.orderType(), event.traceId(), event.reason());
        if (event.orderType() == OrderType.IN_STOCK) {
            orderService.cancelFromStorage(event.orderId());
        } else {
            customOrderService.cancelFromStorage(event.orderId());
        }

        log.info("Order cancelled from storage result. orderId={}, traceId={}", event.orderId(), event.traceId());
        processedMessageService.markProcessed(event.eventId());
    }
}
