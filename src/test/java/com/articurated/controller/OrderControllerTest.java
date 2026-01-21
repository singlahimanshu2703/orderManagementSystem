package com.articurated.controller;

import com.articurated.domain.entity.Order;
import com.articurated.domain.enums.OrderState;
import com.articurated.exception.InvalidStateTransitionException;
import com.articurated.exception.OrderNotFoundException;
import com.articurated.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    private Order createTestOrder(UUID id, OrderState state) {
        Order order = new Order();
        order.setId(id);
        order.setCustomerId(UUID.randomUUID());
        order.setTotalAmount(new BigDecimal("100.00"));
        order.setCurrency("INR");
        order.setState(state);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        return order;
    }

    // A) POST /orders - valid request -> 201 Created
    @Test
    void createOrder_validRequest_returns201() throws Exception {
        UUID orderId = UUID.randomUUID();
        Order order = createTestOrder(orderId, OrderState.PENDING_PAYMENT);

        when(orderService.createOrder(any(UUID.class), any(BigDecimal.class), any(String.class)))
            .thenReturn(order);

        String requestBody = """
            {
                "customerId": "%s",
                "totalAmount": 100.00,
                "currency": "INR"
            }
            """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(orderId.toString()))
            .andExpect(jsonPath("$.state").value("PENDING_PAYMENT"));
    }

    // B) GET /orders/{id} - service returns order -> 200 OK
    @Test
    void getOrder_exists_returns200() throws Exception {
        UUID orderId = UUID.randomUUID();
        Order order = createTestOrder(orderId, OrderState.PAID);

        when(orderService.getOrder(orderId)).thenReturn(order);

        mockMvc.perform(get("/orders/{id}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(orderId.toString()))
            .andExpect(jsonPath("$.state").value("PAID"));
    }

    // C) POST /orders/{id}/state - valid request -> 200 OK
    @Test
    void updateOrderState_validRequest_returns200() throws Exception {
        UUID orderId = UUID.randomUUID();
        Order updatedOrder = createTestOrder(orderId, OrderState.PAID);

        when(orderService.updateOrderState(eq(orderId), eq(OrderState.PAID)))
            .thenReturn(updatedOrder);

        String requestBody = """
            {
                "targetState": "PAID"
            }
            """;

        mockMvc.perform(post("/orders/{id}/state", orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("PAID"));
    }

    // D) Validation error - negative totalAmount -> 400 Bad Request
    @Test
    void createOrder_negativeTotalAmount_returns400() throws Exception {
        String requestBody = """
            {
                "customerId": "%s",
                "totalAmount": -10.00,
                "currency": "INR"
            }
            """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest());
    }

    // E) Exception mapping - OrderNotFoundException -> 404
    @Test
    void getOrder_notFound_returns404WithProblemDetails() throws Exception {
        UUID orderId = UUID.randomUUID();

        when(orderService.getOrder(orderId))
            .thenThrow(new OrderNotFoundException("Order not found: " + orderId));

        mockMvc.perform(get("/orders/{id}", orderId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.detail").value("Order not found: " + orderId));
    }

    // E) Exception mapping - InvalidStateTransitionException -> 400
    @Test
    void updateOrderState_invalidTransition_returns400WithProblemDetails() throws Exception {
        UUID orderId = UUID.randomUUID();

        when(orderService.updateOrderState(eq(orderId), eq(OrderState.DELIVERED)))
            .thenThrow(new InvalidStateTransitionException("Cannot transition order from PENDING_PAYMENT to DELIVERED"));

        String requestBody = """
            {
                "targetState": "DELIVERED"
            }
            """;

        mockMvc.perform(post("/orders/{id}/state", orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("Cannot transition order from PENDING_PAYMENT to DELIVERED"));
    }
}
