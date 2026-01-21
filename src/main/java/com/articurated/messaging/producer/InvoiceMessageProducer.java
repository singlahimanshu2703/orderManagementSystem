package com.articurated.messaging.producer;

import com.articurated.config.RabbitMQConfig;
import com.articurated.messaging.payload.InvoiceMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public InvoiceMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishInvoiceMessage(InvoiceMessage message) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.ORDER_EVENTS_EXCHANGE,
            RabbitMQConfig.ORDER_SHIPPED_ROUTING_KEY,
            message
        );
    }
}
