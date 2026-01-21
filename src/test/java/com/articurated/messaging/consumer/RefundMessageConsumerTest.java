package com.articurated.messaging.consumer;

import com.articurated.messaging.payload.RefundMessage;
import com.articurated.service.RefundService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.verify;

class RefundMessageConsumerTest {

    @Mock
    private RefundService refundService;

    private RefundMessageConsumer consumer;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        consumer = new RefundMessageConsumer(refundService);
    }

    @Test
    void handleRefundMessage_callsRefundServiceWithSameMessage() {
        UUID returnId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("250.00");
        String currency = "INR";

        RefundMessage message = new RefundMessage(returnId, orderId, amount, currency);

        consumer.handleRefundMessage(message);

        verify(refundService).processRefund(message);
    }
}
