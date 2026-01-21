package com.articurated.statemachine;

import com.articurated.domain.enums.ReturnState;
import com.articurated.exception.InvalidStateTransitionException;

public class ReturnStateMachine {

    public boolean isTransitionAllowed(ReturnState from, ReturnState to) {
        if (from == null || to == null) {
            throw new InvalidStateTransitionException("State cannot be null");
        }

        boolean allowed = switch (from) {
            case REQUESTED -> to == ReturnState.APPROVED || to == ReturnState.REJECTED;
            case APPROVED -> to == ReturnState.IN_TRANSIT;
            case IN_TRANSIT -> to == ReturnState.RECEIVED;
            case RECEIVED -> to == ReturnState.COMPLETED;
            case REJECTED, COMPLETED -> false;
        };

        if (!allowed) {
            throw new InvalidStateTransitionException(
                "Cannot transition return from " + from + " to " + to
            );
        }

        return true;
    }
}
