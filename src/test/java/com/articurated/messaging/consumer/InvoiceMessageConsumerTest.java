package com.articurated.messaging.consumer;

import com.articurated.messaging.payload.InvoiceMessage;
import com.articurated.service.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.UUID;

import static org.mockito.Mockito.verify;

class InvoiceMessageConsumerTest {

    @Mock
    private InvoiceService invoiceService;

    private InvoiceMessageConsumer consumer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        consumer = new InvoiceMessageConsumer(invoiceService);
    }

    @Test
    void handleInvoiceMessage_callsInvoiceServiceWithCorrectArgs() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        InvoiceMessage message = new InvoiceMessage(orderId, customerId);

        consumer.handleInvoiceMessage(message);

        verify(invoiceService).generateInvoiceAndSendEmail(orderId, customerId);
    }
}
