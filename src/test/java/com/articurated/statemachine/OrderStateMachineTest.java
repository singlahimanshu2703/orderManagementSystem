package com.articurated.statemachine;

import com.articurated.domain.enums.OrderState;
import com.articurated.exception.InvalidStateTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStateMachineTest {

    private OrderStateMachine stateMachine;

    @BeforeEach
    void setUp() {
        stateMachine = new OrderStateMachine();
    }

    // Valid transitions
    @Test
    void pendingPaymentToPaid_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(OrderState.PENDING_PAYMENT, OrderState.PAID));
    }

    @Test
    void paidToProcessingInWarehouse_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(OrderState.PAID, OrderState.PROCESSING_IN_WAREHOUSE));
    }

    @Test
    void processingInWarehouseToShipped_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(OrderState.PROCESSING_IN_WAREHOUSE, OrderState.SHIPPED));
    }

    @Test
    void shippedToDelivered_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(OrderState.SHIPPED, OrderState.DELIVERED));
    }

    // Cancel transitions
    @Test
    void pendingPaymentToCancelled_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(OrderState.PENDING_PAYMENT, OrderState.CANCELLED));
    }

    @Test
    void paidToCancelled_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(OrderState.PAID, OrderState.CANCELLED));
    }

    // Invalid transition
    @Test
    void paidToDelivered_shouldThrowException() {
        InvalidStateTransitionException ex = assertThrows(
            InvalidStateTransitionException.class,
            () -> stateMachine.isTransitionAllowed(OrderState.PAID, OrderState.DELIVERED)
        );
        assertTrue(ex.getMessage().contains("Cannot transition order from PAID to DELIVERED"));
    }

    // Null inputs
    @Test
    void nullFromState_shouldThrowException() {
        assertThrows(InvalidStateTransitionException.class,
            () -> stateMachine.isTransitionAllowed(null, OrderState.PAID));
    }

    @Test
    void nullToState_shouldThrowException() {
        assertThrows(InvalidStateTransitionException.class,
            () -> stateMachine.isTransitionAllowed(OrderState.PENDING_PAYMENT, null));
    }
}
