package com.articurated.service;

import com.articurated.exception.PaymentGatewayException;
import com.articurated.integration.PaymentGatewayClient;
import com.articurated.messaging.payload.RefundMessage;
import org.springframework.stereotype.Service;

@Service
public class RefundService {

    private final PaymentGatewayClient paymentGatewayClient;

    public RefundService(PaymentGatewayClient paymentGatewayClient) {
        this.paymentGatewayClient = paymentGatewayClient;
    }

    public void processRefund(RefundMessage message) {
        boolean success = paymentGatewayClient.refund(
            message.getOrderId(),
            message.getReturnId(),
            message.getAmount(),
            message.getCurrency()
        );

        if (success) {
            System.out.println("Refund successful for return " + message.getReturnId() +
                    ", amount " + message.getAmount() + " " + message.getCurrency());
        } else {
            throw new PaymentGatewayException("Refund failed for return " + message.getReturnId());
        }
    }
}
