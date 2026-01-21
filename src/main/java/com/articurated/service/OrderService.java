package com.articurated.service;

import com.articurated.audit.OrderAuditService;
import com.articurated.domain.entity.Order;
import com.articurated.domain.enums.OrderState;
import com.articurated.exception.OrderNotFoundException;
import com.articurated.messaging.payload.InvoiceMessage;
import com.articurated.messaging.producer.InvoiceMessageProducer;
import com.articurated.repository.OrderRepository;
import com.articurated.statemachine.OrderStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderAuditService orderAuditService;
    private final OrderStateMachine orderStateMachine;
    private final InvoiceMessageProducer invoiceMessageProducer;

    public OrderService(OrderRepository orderRepository,
                        OrderAuditService orderAuditService,
                        InvoiceMessageProducer invoiceMessageProducer) {
        this.orderRepository = orderRepository;
        this.orderAuditService = orderAuditService;
        this.orderStateMachine = new OrderStateMachine();
        this.invoiceMessageProducer = invoiceMessageProducer;
    }

    public Order createOrder(UUID customerId, BigDecimal totalAmount, String currency) {
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setCustomerId(customerId);
        order.setTotalAmount(totalAmount);
        order.setCurrency(currency);
        order.setState(OrderState.PENDING_PAYMENT);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }

    public List<Order> listOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order updateOrderState(UUID orderId, OrderState targetState) {
        Order order = getOrder(orderId);
        OrderState fromState = order.getState();

        orderStateMachine.isTransitionAllowed(fromState, targetState);

        order.setState(targetState);
        order.setUpdatedAt(LocalDateTime.now());
        Order savedOrder = orderRepository.save(order);

        orderAuditService.recordStateChange(orderId, fromState, targetState, "SYSTEM", null);

        // Publish invoice message when order is shipped
        if (targetState == OrderState.SHIPPED) {
            InvoiceMessage invoiceMessage = new InvoiceMessage(savedOrder.getId(), savedOrder.getCustomerId());
            invoiceMessageProducer.publishInvoiceMessage(invoiceMessage);
        }

        return savedOrder;
    }

    @Transactional
    public Order cancelOrder(UUID orderId) {
        return updateOrderState(orderId, OrderState.CANCELLED);
    }
}
