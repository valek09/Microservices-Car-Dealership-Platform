package org.example.infrastructure.messaging;

public final class MessagingConstants {

    public static final String EXCHANGE = "car-dealership.orders";
    public static final String ORDER_SENT_ROUTING_KEY = "order.sent.for.approval";
    public static final String ORDER_APPROVED_ROUTING_KEY = "order.approved";
    public static final String ORDER_REJECTED_ROUTING_KEY = "order.rejected";
    public static final String ORDER_APPROVED_QUEUE = "order-service.order-approved";
    public static final String ORDER_REJECTED_QUEUE = "order-service.order-rejected";

    private MessagingConstants() {
    }
}
