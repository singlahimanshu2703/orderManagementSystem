package com.articurated.messaging.producer;

import com.articurated.config.RabbitMQConfig;
import com.articurated.messaging.payload.RefundMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RefundMessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public RefundMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishRefundMessage(RefundMessage message) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.RETURN_EVENTS_EXCHANGE,
            RabbitMQConfig.RETURN_COMPLETED_ROUTING_KEY,
            message
        );
    }
}
