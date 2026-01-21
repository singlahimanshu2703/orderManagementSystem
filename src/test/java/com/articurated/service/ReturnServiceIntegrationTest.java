package com.articurated.service;

import com.articurated.domain.entity.Order;
import com.articurated.domain.entity.ReturnRequest;
import com.articurated.domain.enums.OrderState;
import com.articurated.domain.enums.ReturnState;
import com.articurated.messaging.payload.RefundMessage;
import com.articurated.messaging.producer.InvoiceMessageProducer;
import com.articurated.messaging.producer.RefundMessageProducer;
import com.articurated.repository.OrderRepository;
import com.articurated.repository.OrderStateHistoryRepository;
import com.articurated.repository.ReturnRequestRepository;
import com.articurated.repository.ReturnStateHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class ReturnServiceIntegrationTest {

    @Autowired
    private ReturnService returnService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ReturnRequestRepository returnRequestRepository;

    @Autowired
    private ReturnStateHistoryRepository returnStateHistoryRepository;

    @Autowired
    private OrderStateHistoryRepository orderStateHistoryRepository;

    @MockBean
    private InvoiceMessageProducer invoiceMessageProducer;

    @MockBean
    private RefundMessageProducer refundMessageProducer;

    @BeforeEach
    void setUp() {
        returnStateHistoryRepository.deleteAll();
        returnRequestRepository.deleteAll();
        orderStateHistoryRepository.deleteAll();
        orderRepository.deleteAll();
    }

    private Order createDeliveredOrder(BigDecimal amount, String currency) {
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomerId(UUID.randomUUID());
        order.setTotalAmount(amount);
        order.setCurrency(currency);
        order.setState(OrderState.DELIVERED);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    @Test
    void updateReturnState_toCompleted_publishesRefundMessage() {
        // Create delivered order
        BigDecimal orderAmount = new BigDecimal("500.00");
        String orderCurrency = "INR";
        Order order = createDeliveredOrder(orderAmount, orderCurrency);

        // Create return
        ReturnRequest returnRequest = returnService.createReturn(order.getId(), "Product damaged");

        // Progress return: REQUESTED -> APPROVED -> IN_TRANSIT -> RECEIVED
        returnService.updateReturnState(returnRequest.getId(), ReturnState.APPROVED);
        returnService.updateReturnState(returnRequest.getId(), ReturnState.IN_TRANSIT);
        returnService.updateReturnState(returnRequest.getId(), ReturnState.RECEIVED);

        long historyCountBefore = returnStateHistoryRepository.count();

        // Update to COMPLETED
        ReturnRequest completed = returnService.updateReturnState(returnRequest.getId(), ReturnState.COMPLETED);

        // Verify state changed
        assertEquals(ReturnState.COMPLETED, completed.getState());

        // Verify history row inserted
        assertEquals(historyCountBefore + 1, returnStateHistoryRepository.count());

        // Verify RefundMessageProducer called once with correct data
        ArgumentCaptor<RefundMessage> captor = ArgumentCaptor.forClass(RefundMessage.class);
        verify(refundMessageProducer, times(1)).publishRefundMessage(captor.capture());

        RefundMessage message = captor.getValue();
        assertEquals(returnRequest.getId(), message.getReturnId());
        assertEquals(order.getId(), message.getOrderId());
        assertEquals(0, orderAmount.compareTo(message.getAmount())); // BigDecimal comparison
        assertEquals(orderCurrency, message.getCurrency());
    }

    @Test
    void updateReturnState_notCompleted_doesNotPublishRefundMessage() {
        Order order = createDeliveredOrder(new BigDecimal("100.00"), "INR");
        ReturnRequest returnRequest = returnService.createReturn(order.getId(), "Wrong item");

        // Update to APPROVED (not COMPLETED)
        returnService.updateReturnState(returnRequest.getId(), ReturnState.APPROVED);

        // Verify RefundMessageProducer NOT called
        verify(refundMessageProducer, never()).publishRefundMessage(any());
    }
}
