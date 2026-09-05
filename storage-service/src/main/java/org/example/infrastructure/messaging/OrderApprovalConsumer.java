package org.example.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.service.AssemblyOrderService;
import org.example.application.service.ProcessedMessageService;
import org.example.events.OrderSentForApprovalEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderApprovalConsumer {

    private final AssemblyOrderService assemblyOrderService;
    private final ProcessedMessageService processedMessageService;

    @RabbitListener(queues = MessagingConstants.ORDER_SENT_QUEUE)
    @Transactional
    public void onOrderSent(OrderSentForApprovalEvent event) {
        if (processedMessageService.isProcessed(event.eventId())) {
            return;
        }

        log.info("Received order sent for approval. orderId={}, orderType={}, traceId={}",
                event.orderId(), event.orderType(), event.traceId());
        assemblyOrderService.processOrderForAssembly(event);
        log.info("Finished processing order for assembly. orderId={}, traceId={}", event.orderId(), event.traceId());
        processedMessageService.markProcessed(event.eventId());
    }
}
