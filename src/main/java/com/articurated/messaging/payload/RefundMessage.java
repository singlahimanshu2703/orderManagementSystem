package com.articurated.messaging.payload;

import java.math.BigDecimal;
import java.util.UUID;

public class RefundMessage {

    private UUID returnId;
    private UUID orderId;
    private BigDecimal amount;
    private String currency;

    public RefundMessage() {
    }

    public RefundMessage(UUID returnId, UUID orderId, BigDecimal amount, String currency) {
        this.returnId = returnId;
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
    }

    public UUID getReturnId() {
        return returnId;
    }

    public void setReturnId(UUID returnId) {
        this.returnId = returnId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public void setOrderId(UUID orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
