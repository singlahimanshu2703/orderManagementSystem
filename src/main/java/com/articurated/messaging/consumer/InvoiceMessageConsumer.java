package com.articurated.messaging.consumer;

import com.articurated.config.RabbitMQConfig;
import com.articurated.messaging.payload.InvoiceMessage;
import com.articurated.service.InvoiceService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InvoiceMessageConsumer {

    private final InvoiceService invoiceService;

    public InvoiceMessageConsumer(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @RabbitListener(queues = RabbitMQConfig.INVOICE_QUEUE)
    public void handleInvoiceMessage(InvoiceMessage message) {
        System.out.println("Received invoice message for order: " + message.getOrderId());
        invoiceService.generateInvoiceAndSendEmail(message.getOrderId(), message.getCustomerId());
    }
}
