package org.example.infrastructure.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitTopologyConfig {

    @Bean
    DirectExchange orderExchange() {
        return new DirectExchange(MessagingConstants.EXCHANGE, true, false);
    }

    @Bean
    Queue orderApprovedQueue() {
        return new Queue(MessagingConstants.ORDER_APPROVED_QUEUE, true);
    }

    @Bean
    Queue orderRejectedQueue() {
        return new Queue(MessagingConstants.ORDER_REJECTED_QUEUE, true);
    }

    @Bean
    Binding orderApprovedBinding(Queue orderApprovedQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderApprovedQueue)
                .to(orderExchange)
                .with(MessagingConstants.ORDER_APPROVED_ROUTING_KEY);
    }

    @Bean
    Binding orderRejectedBinding(Queue orderRejectedQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderRejectedQueue)
                .to(orderExchange)
                .with(MessagingConstants.ORDER_REJECTED_ROUTING_KEY);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
