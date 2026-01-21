package com.articurated.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Order events
    public static final String ORDER_EVENTS_EXCHANGE = "order.events";
    public static final String INVOICE_QUEUE = "invoice.queue";
    public static final String ORDER_SHIPPED_ROUTING_KEY = "order.shipped";

    // Return events
    public static final String RETURN_EVENTS_EXCHANGE = "return.events";
    public static final String REFUND_QUEUE = "refund.queue";
    public static final String RETURN_COMPLETED_ROUTING_KEY = "return.completed";

    // Order events exchange
    @Bean
    public TopicExchange orderEventsExchange() {
        return new TopicExchange(ORDER_EVENTS_EXCHANGE);
    }

    // Invoice queue
    @Bean
    public Queue invoiceQueue() {
        return new Queue(INVOICE_QUEUE, true);
    }

    // Bind invoice queue to order events exchange
    @Bean
    public Binding invoiceQueueBinding(Queue invoiceQueue, TopicExchange orderEventsExchange) {
        return BindingBuilder.bind(invoiceQueue).to(orderEventsExchange).with(ORDER_SHIPPED_ROUTING_KEY);
    }

    // Return events exchange
    @Bean
    public TopicExchange returnEventsExchange() {
        return new TopicExchange(RETURN_EVENTS_EXCHANGE);
    }

    // Refund queue
    @Bean
    public Queue refundQueue() {
        return new Queue(REFUND_QUEUE, true);
    }

    // Bind refund queue to return events exchange
    @Bean
    public Binding refundQueueBinding(Queue refundQueue, TopicExchange returnEventsExchange) {
        return BindingBuilder.bind(refundQueue).to(returnEventsExchange).with(RETURN_COMPLETED_ROUTING_KEY);
    }

    // JSON message converter
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate with JSON converter
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        return rabbitTemplate;
    }
}
