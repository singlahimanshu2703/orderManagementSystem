package com.articurated.statemachine;

import com.articurated.domain.enums.OrderState;
import com.articurated.exception.InvalidStateTransitionException;

public class OrderStateMachine {

    public boolean isTransitionAllowed(OrderState from, OrderState to) {
        if (from == null || to == null) {
            throw new InvalidStateTransitionException("State cannot be null");
        }

        boolean allowed = switch (from) {
            case PENDING_PAYMENT -> to == OrderState.PAID || to == OrderState.CANCELLED;
            case PAID -> to == OrderState.PROCESSING_IN_WAREHOUSE || to == OrderState.CANCELLED;
            case PROCESSING_IN_WAREHOUSE -> to == OrderState.SHIPPED;
            case SHIPPED -> to == OrderState.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };

        if (!allowed) {
            throw new InvalidStateTransitionException(
                "Cannot transition order from " + from + " to " + to
            );
        }

        return true;
    }
}
