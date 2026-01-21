package com.articurated.integration;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentGatewayClient {

    boolean refund(UUID orderId, UUID returnId, BigDecimal amount, String currency);
}
