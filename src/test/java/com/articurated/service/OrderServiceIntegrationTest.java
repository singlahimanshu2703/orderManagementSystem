package com.articurated.service;

import com.articurated.domain.entity.Order;
import com.articurated.domain.enums.OrderState;
import com.articurated.messaging.payload.InvoiceMessage;
import com.articurated.messaging.producer.InvoiceMessageProducer;
import com.articurated.messaging.producer.RefundMessageProducer;
import com.articurated.repository.OrderRepository;
import com.articurated.repository.OrderStateHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderStateHistoryRepository orderStateHistoryRepository;

    @MockBean
    private InvoiceMessageProducer invoiceMessageProducer;

    @MockBean
    private RefundMessageProducer refundMessageProducer;

    @BeforeEach
    void setUp() {
        orderStateHistoryRepository.deleteAll();
        orderRepository.deleteAll();
    }

    @Test
    void updateOrderState_toShipped_publishesInvoiceMessage() {
        // Create order and progress to PROCESSING_IN_WAREHOUSE
        Order order = orderService.createOrder(UUID.randomUUID(), new BigDecimal("250.00"), "INR");
        orderService.updateOrderState(order.getId(), OrderState.PAID);
        orderService.updateOrderState(order.getId(), OrderState.PROCESSING_IN_WAREHOUSE);

        long historyCountBefore = orderStateHistoryRepository.count();

        // Update to SHIPPED
        Order updated = orderService.updateOrderState(order.getId(), OrderState.SHIPPED);

        // Verify state changed
        assertEquals(OrderState.SHIPPED, updated.getState());

        // Verify history row inserted
        assertEquals(historyCountBefore + 1, orderStateHistoryRepository.count());

        // Verify InvoiceMessageProducer called once with correct data
        ArgumentCaptor<InvoiceMessage> captor = ArgumentCaptor.forClass(InvoiceMessage.class);
        verify(invoiceMessageProducer, times(1)).publishInvoiceMessage(captor.capture());

        InvoiceMessage message = captor.getValue();
        assertEquals(order.getId(), message.getOrderId());
        assertEquals(order.getCustomerId(), message.getCustomerId());
    }

    @Test
    void updateOrderState_notShipped_doesNotPublishInvoiceMessage() {
        Order order = orderService.createOrder(UUID.randomUUID(), new BigDecimal("100.00"), "INR");

        // Update to PAID (not SHIPPED)
        orderService.updateOrderState(order.getId(), OrderState.PAID);

        // Verify InvoiceMessageProducer NOT called
        verify(invoiceMessageProducer, never()).publishInvoiceMessage(any());
    }

    @Test
    void cancelOrder_createsAuditHistoryRow() {
        Order order = orderService.createOrder(UUID.randomUUID(), new BigDecimal("100.00"), "INR");
        long historyCountBefore = orderStateHistoryRepository.count();

        Order cancelled = orderService.cancelOrder(order.getId());

        assertEquals(OrderState.CANCELLED, cancelled.getState());
        assertEquals(historyCountBefore + 1, orderStateHistoryRepository.count());
    }
}
