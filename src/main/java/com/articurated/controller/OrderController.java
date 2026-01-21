package com.articurated.controller;

import com.articurated.domain.entity.Order;
import com.articurated.domain.enums.OrderState;
import com.articurated.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest request) {
        validateCreateOrderRequest(request);
        UUID customerId = UUID.fromString(request.customerId);
        Order order = orderService.createOrder(customerId, request.totalAmount, request.currency);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable UUID id) {
        Order order = orderService.getOrder(id);
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<List<Order>> listOrders() {
        List<Order> orders = orderService.listOrders();
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/{id}/state")
    public ResponseEntity<Order> updateOrderState(@PathVariable UUID id,
                                                  @RequestBody UpdateStateRequest request) {
        validateUpdateStateRequest(request);
        OrderState targetState = OrderState.valueOf(request.targetState);
        Order order = orderService.updateOrderState(id, targetState);
        return ResponseEntity.ok(order);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable UUID id) {
        Order order = orderService.cancelOrder(id);
        return ResponseEntity.ok(order);
    }

    private void validateCreateOrderRequest(CreateOrderRequest request) {
        if (request.customerId == null || request.customerId.isBlank()) {
            throw new IllegalArgumentException("customerId is required");
        }
        try {
            UUID.fromString(request.customerId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("customerId must be a valid UUID");
        }
        if (request.totalAmount == null || request.totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("totalAmount must be positive");
        }
        if (request.currency == null || request.currency.isBlank()) {
            throw new IllegalArgumentException("currency is required");
        }
    }

    private void validateUpdateStateRequest(UpdateStateRequest request) {
        if (request.targetState == null || request.targetState.isBlank()) {
            throw new IllegalArgumentException("targetState is required");
        }
        try {
            OrderState.valueOf(request.targetState);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("targetState must be a valid OrderState");
        }
    }

    // --- Request DTOs (static inner classes) ---

    public static class CreateOrderRequest {
        public String customerId;
        public BigDecimal totalAmount;
        public String currency;
    }

    public static class UpdateStateRequest {
        public String targetState;
    }
}
