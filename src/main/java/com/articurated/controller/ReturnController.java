package com.articurated.controller;

import com.articurated.domain.entity.ReturnRequest;
import com.articurated.domain.enums.ReturnState;
import com.articurated.service.ReturnService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/returns")
public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @PostMapping
    public ResponseEntity<ReturnRequest> createReturn(@RequestBody CreateReturnRequest request) {
        validateCreateReturnRequest(request);
        UUID orderId = UUID.fromString(request.orderId);
        ReturnRequest returnRequest = returnService.createReturn(orderId, request.reason);
        return ResponseEntity.status(HttpStatus.CREATED).body(returnRequest);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReturnRequest> getReturn(@PathVariable UUID id) {
        ReturnRequest returnRequest = returnService.getReturn(id);
        return ResponseEntity.ok(returnRequest);
    }

    @GetMapping
    public ResponseEntity<List<ReturnRequest>> listReturns() {
        List<ReturnRequest> returns = returnService.listReturns();
        return ResponseEntity.ok(returns);
    }

    @PostMapping("/{id}/state")
    public ResponseEntity<ReturnRequest> updateReturnState(@PathVariable UUID id,
                                                           @RequestBody UpdateStateRequest request) {
        validateUpdateStateRequest(request);
        ReturnState targetState = ReturnState.valueOf(request.targetState);
        ReturnRequest returnRequest = returnService.updateReturnState(id, targetState);
        return ResponseEntity.ok(returnRequest);
    }

    private void validateCreateReturnRequest(CreateReturnRequest request) {
        if (request.orderId == null || request.orderId.isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }
        try {
            UUID.fromString(request.orderId);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("orderId must be a valid UUID");
        }
        if (request.reason == null || request.reason.isBlank()) {
            throw new IllegalArgumentException("reason is required");
        }
    }

    private void validateUpdateStateRequest(UpdateStateRequest request) {
        if (request.targetState == null || request.targetState.isBlank()) {
            throw new IllegalArgumentException("targetState is required");
        }
        try {
            ReturnState.valueOf(request.targetState);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("targetState must be a valid ReturnState");
        }
    }

    // --- Request DTOs (static inner classes) ---

    public static class CreateReturnRequest {
        public String orderId;
        public String reason;
    }

    public static class UpdateStateRequest {
        public String targetState;
    }
}
