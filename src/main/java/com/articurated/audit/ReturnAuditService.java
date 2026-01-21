package com.articurated.audit;

import com.articurated.domain.entity.ReturnStateHistory;
import com.articurated.domain.enums.ReturnState;
import com.articurated.repository.ReturnStateHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ReturnAuditService {

    private final ReturnStateHistoryRepository returnStateHistoryRepository;

    public ReturnAuditService(ReturnStateHistoryRepository returnStateHistoryRepository) {
        this.returnStateHistoryRepository = returnStateHistoryRepository;
    }

    public void recordStateChange(UUID returnId, ReturnState fromState, ReturnState toState,
                                  String changedBy, String note) {
        ReturnStateHistory history = new ReturnStateHistory();
        history.setId(UUID.randomUUID());
        history.setReturnId(returnId);
        history.setFromState(fromState);
        history.setToState(toState);
        history.setChangedAt(LocalDateTime.now());
        history.setChangedBy(changedBy);
        history.setNote(note);

        returnStateHistoryRepository.save(history);
    }
}
