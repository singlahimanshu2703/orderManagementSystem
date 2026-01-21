package com.articurated.service;

import com.articurated.audit.ReturnAuditService;
import com.articurated.domain.entity.Order;
import com.articurated.domain.entity.ReturnRequest;
import com.articurated.domain.enums.OrderState;
import com.articurated.domain.enums.ReturnState;
import com.articurated.exception.OrderNotFoundException;
import com.articurated.exception.ReturnNotFoundException;
import com.articurated.messaging.payload.RefundMessage;
import com.articurated.messaging.producer.RefundMessageProducer;
import com.articurated.repository.OrderRepository;
import com.articurated.repository.ReturnRequestRepository;
import com.articurated.statemachine.ReturnStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReturnService {

    private final ReturnRequestRepository returnRequestRepository;
    private final OrderRepository orderRepository;
    private final ReturnAuditService returnAuditService;
    private final ReturnStateMachine returnStateMachine;
    private final RefundMessageProducer refundMessageProducer;

    public ReturnService(ReturnRequestRepository returnRequestRepository,
                         OrderRepository orderRepository,
                         ReturnAuditService returnAuditService,
                         RefundMessageProducer refundMessageProducer) {
        this.returnRequestRepository = returnRequestRepository;
        this.orderRepository = orderRepository;
        this.returnAuditService = returnAuditService;
        this.returnStateMachine = new ReturnStateMachine();
        this.refundMessageProducer = refundMessageProducer;
    }

    @Transactional
    public ReturnRequest createReturn(UUID orderId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        if (order.getState() != OrderState.DELIVERED) {
            throw new IllegalArgumentException("Return can only be initiated for DELIVERED orders");
        }

        if (returnRequestRepository.findByOrderId(orderId).isPresent()) {
            throw new IllegalArgumentException("Return already exists for this order");
        }

        ReturnRequest returnRequest = new ReturnRequest();
        returnRequest.setId(UUID.randomUUID());
        returnRequest.setOrderId(orderId);
        returnRequest.setReason(reason);
        returnRequest.setState(ReturnState.REQUESTED);
        returnRequest.setCreatedAt(LocalDateTime.now());
        returnRequest.setUpdatedAt(LocalDateTime.now());

        ReturnRequest saved = returnRequestRepository.save(returnRequest);

        returnAuditService.recordStateChange(saved.getId(), null, ReturnState.REQUESTED, "SYSTEM", null);

        return saved;
    }

    public ReturnRequest getReturn(UUID returnId) {
        return returnRequestRepository.findById(returnId)
                .orElseThrow(() -> new ReturnNotFoundException("Return not found: " + returnId));
    }

    public List<ReturnRequest> listReturns() {
        return returnRequestRepository.findAll();
    }

    @Transactional
    public ReturnRequest updateReturnState(UUID returnId, ReturnState targetState) {
        ReturnRequest returnRequest = getReturn(returnId);
        ReturnState fromState = returnRequest.getState();

        returnStateMachine.isTransitionAllowed(fromState, targetState);

        returnRequest.setState(targetState);
        returnRequest.setUpdatedAt(LocalDateTime.now());
        ReturnRequest saved = returnRequestRepository.save(returnRequest);

        returnAuditService.recordStateChange(returnId, fromState, targetState, "SYSTEM", null);

        // Publish refund message when return is completed
        if (targetState == ReturnState.COMPLETED) {
            Order order = orderRepository.findById(saved.getOrderId())
                    .orElseThrow(() -> new OrderNotFoundException("Order not found: " + saved.getOrderId()));

            RefundMessage refundMessage = new RefundMessage(
                saved.getId(),
                order.getId(),
                order.getTotalAmount(),
                order.getCurrency()
            );
            refundMessageProducer.publishRefundMessage(refundMessage);
        }

        return saved;
    }
}
