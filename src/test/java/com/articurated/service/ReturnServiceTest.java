package com.articurated.service;

import com.articurated.domain.entity.Order;
import com.articurated.domain.entity.ReturnRequest;
import com.articurated.domain.enums.OrderState;
import com.articurated.domain.enums.ReturnState;
import com.articurated.messaging.producer.InvoiceMessageProducer;
import com.articurated.messaging.producer.RefundMessageProducer;
import com.articurated.repository.OrderRepository;
import com.articurated.repository.ReturnRequestRepository;
import com.articurated.repository.ReturnStateHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class ReturnServiceTest {

    @Autowired
    private ReturnService returnService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ReturnRequestRepository returnRequestRepository;

    @Autowired
    private ReturnStateHistoryRepository returnStateHistoryRepository;

    @MockBean
    private InvoiceMessageProducer invoiceMessageProducer;

    @MockBean
    private RefundMessageProducer refundMessageProducer;

    @BeforeEach
    void setUp() {
        returnStateHistoryRepository.deleteAll();
        returnRequestRepository.deleteAll();
        orderRepository.deleteAll();
    }

    private Order createDeliveredOrder() {
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomerId(UUID.randomUUID());
        order.setTotalAmount(new BigDecimal("100.00"));
        order.setCurrency("INR");
        order.setState(OrderState.DELIVERED);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    private Order createPendingOrder() {
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomerId(UUID.randomUUID());
        order.setTotalAmount(new BigDecimal("100.00"));
        order.setCurrency("INR");
        order.setState(OrderState.PENDING_PAYMENT);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Test
    void createReturn_orderNotDelivered_shouldThrowException() {
        Order order = createPendingOrder();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> returnService.createReturn(order.getId(), "Defective"));

        assertTrue(ex.getMessage().contains("DELIVERED"));
    }

    @Test
    void createReturn_orderDelivered_shouldSucceedAndInsertHistory() {
        Order order = createDeliveredOrder();
        long historyCountBefore = returnStateHistoryRepository.count();

        ReturnRequest returnRequest = returnService.createReturn(order.getId(), "Defective");

        assertEquals(ReturnState.REQUESTED, returnRequest.getState());
        assertEquals(order.getId(), returnRequest.getOrderId());
        assertEquals(historyCountBefore + 1, returnStateHistoryRepository.count());
    }

    @Test
    void createReturn_duplicateReturn_shouldThrowException() {
        Order order = createDeliveredOrder();
        returnService.createReturn(order.getId(), "Defective");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> returnService.createReturn(order.getId(), "Changed mind"));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    void updateReturnState_validTransition_shouldInsertHistory() {
        Order order = createDeliveredOrder();
        ReturnRequest returnRequest = returnService.createReturn(order.getId(), "Defective");
        long historyCountBefore = returnStateHistoryRepository.count();

        ReturnRequest updated = returnService.updateReturnState(returnRequest.getId(), ReturnState.APPROVED);

        assertEquals(ReturnState.APPROVED, updated.getState());
        assertEquals(historyCountBefore + 1, returnStateHistoryRepository.count());
    }
}
