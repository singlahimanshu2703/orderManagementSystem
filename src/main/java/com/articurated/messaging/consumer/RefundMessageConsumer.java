package com.articurated.messaging.consumer;

import com.articurated.config.RabbitMQConfig;
import com.articurated.messaging.payload.RefundMessage;
import com.articurated.service.RefundService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RefundMessageConsumer {

    private final RefundService refundService;

    public RefundMessageConsumer(RefundService refundService) {
        this.refundService = refundService;
    }

    @RabbitListener(queues = RabbitMQConfig.REFUND_QUEUE)
    public void handleRefundMessage(RefundMessage message) {
        System.out.println("Received refund message for return: " + message.getReturnId());
        refundService.processRefund(message);
    }
}
