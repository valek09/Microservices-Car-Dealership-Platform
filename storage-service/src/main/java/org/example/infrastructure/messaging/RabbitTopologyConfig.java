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
    Queue orderSentQueue() {
        return new Queue(MessagingConstants.ORDER_SENT_QUEUE, true);
    }

    @Bean
    Binding orderSentBinding(Queue orderSentQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderSentQueue)
                .to(orderExchange)
                .with(MessagingConstants.ORDER_SENT_ROUTING_KEY);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
