package com.articurated.statemachine;

import com.articurated.domain.enums.ReturnState;
import com.articurated.exception.InvalidStateTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReturnStateMachineTest {

    private ReturnStateMachine stateMachine;

    @BeforeEach
    void setUp() {
        stateMachine = new ReturnStateMachine();
    }

    // Valid transitions
    @Test
    void requestedToApproved_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(ReturnState.REQUESTED, ReturnState.APPROVED));
    }

    @Test
    void requestedToRejected_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(ReturnState.REQUESTED, ReturnState.REJECTED));
    }

    @Test
    void approvedToInTransit_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(ReturnState.APPROVED, ReturnState.IN_TRANSIT));
    }

    @Test
    void inTransitToReceived_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(ReturnState.IN_TRANSIT, ReturnState.RECEIVED));
    }

    @Test
    void receivedToCompleted_shouldBeAllowed() {
        assertTrue(stateMachine.isTransitionAllowed(ReturnState.RECEIVED, ReturnState.COMPLETED));
    }

    // Invalid transition
    @Test
    void approvedToCompleted_shouldThrowException() {
        InvalidStateTransitionException ex = assertThrows(
            InvalidStateTransitionException.class,
            () -> stateMachine.isTransitionAllowed(ReturnState.APPROVED, ReturnState.COMPLETED)
        );
        assertTrue(ex.getMessage().contains("Cannot transition return from APPROVED to COMPLETED"));
    }

    // Null inputs
    @Test
    void nullFromState_shouldThrowException() {
        assertThrows(InvalidStateTransitionException.class,
            () -> stateMachine.isTransitionAllowed(null, ReturnState.APPROVED));
    }

    @Test
    void nullToState_shouldThrowException() {
        assertThrows(InvalidStateTransitionException.class,
            () -> stateMachine.isTransitionAllowed(ReturnState.REQUESTED, null));
    }
}
