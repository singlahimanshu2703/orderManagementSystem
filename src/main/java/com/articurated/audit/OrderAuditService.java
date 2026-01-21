package com.articurated.audit;

import com.articurated.domain.entity.OrderStateHistory;
import com.articurated.domain.enums.OrderState;
import com.articurated.repository.OrderStateHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderAuditService {

    private final OrderStateHistoryRepository orderStateHistoryRepository;

    public OrderAuditService(OrderStateHistoryRepository orderStateHistoryRepository) {
        this.orderStateHistoryRepository = orderStateHistoryRepository;
    }

    public void recordStateChange(UUID orderId, OrderState fromState, OrderState toState,
                                  String changedBy, String note) {
        OrderStateHistory history = new OrderStateHistory();
        history.setId(UUID.randomUUID());
        history.setOrderId(orderId);
        history.setFromState(fromState);
        history.setToState(toState);
        history.setChangedAt(LocalDateTime.now());
        history.setChangedBy(changedBy);
        history.setNote(note);

        orderStateHistoryRepository.save(history);
    }
}
