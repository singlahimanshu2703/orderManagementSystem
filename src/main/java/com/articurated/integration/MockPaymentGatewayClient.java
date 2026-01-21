package com.articurated.integration;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class MockPaymentGatewayClient implements PaymentGatewayClient {

    @Override
    public boolean refund(UUID orderId, UUID returnId, BigDecimal amount, String currency) {
        // Mock implementation: always returns success
        System.out.println("MockPaymentGateway: Processing refund for order " + orderId +
                ", return " + returnId + ", amount " + amount + " " + currency);
        return true;
    }
}
