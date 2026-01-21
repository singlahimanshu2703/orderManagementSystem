package com.articurated.service;

import com.articurated.domain.entity.Order;
import com.articurated.domain.enums.OrderState;
import com.articurated.exception.InvalidStateTransitionException;
import com.articurated.messaging.producer.InvoiceMessageProducer;
import com.articurated.messaging.producer.RefundMessageProducer;
import com.articurated.repository.OrderRepository;
import com.articurated.repository.OrderStateHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceTest {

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
    void createOrder_shouldCreateWithPendingPaymentState() {
        Order order = orderService.createOrder(UUID.randomUUID(), new BigDecimal("100.00"), "INR");

        assertNotNull(order.getId());
        assertEquals(OrderState.PENDING_PAYMENT, order.getState());
    }

    @Test
    void updateOrderState_toPaid_shouldUpdateStateAndInsertHistory() {
        Order order = orderService.createOrder(UUID.randomUUID(), new BigDecimal("100.00"), "INR");
        long historyCountBefore = orderStateHistoryRepository.count();

        Order updated = orderService.updateOrderState(order.getId(), OrderState.PAID);

        assertEquals(OrderState.PAID, updated.getState());
        assertEquals(historyCountBefore + 1, orderStateHistoryRepository.count());
    }

    @Test
    void updateOrderState_invalidTransition_shouldThrowException() {
        Order order = orderService.createOrder(UUID.randomUUID(), new BigDecimal("100.00"), "INR");

        assertThrows(InvalidStateTransitionException.class,
            () -> orderService.updateOrderState(order.getId(), OrderState.DELIVERED));
    }
}
