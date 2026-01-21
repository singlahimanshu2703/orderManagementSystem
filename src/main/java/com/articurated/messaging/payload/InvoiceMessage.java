package com.articurated.messaging.payload;

import java.util.UUID;

public class InvoiceMessage {

    private UUID orderId;
    private UUID customerId;

    public InvoiceMessage() {
    }

    public InvoiceMessage(UUID orderId, UUID customerId) {
        this.orderId = orderId;
        this.customerId = customerId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }
}
