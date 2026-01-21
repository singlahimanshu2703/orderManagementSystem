package com.articurated.controller;

import com.articurated.domain.entity.ReturnRequest;
import com.articurated.domain.enums.ReturnState;
import com.articurated.exception.InvalidStateTransitionException;
import com.articurated.exception.ReturnNotFoundException;
import com.articurated.service.ReturnService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReturnController.class)
class ReturnControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReturnService returnService;

    private ReturnRequest createTestReturn(UUID id, UUID orderId, ReturnState state) {
        ReturnRequest returnRequest = new ReturnRequest();
        returnRequest.setId(id);
        returnRequest.setOrderId(orderId);
        returnRequest.setReason("Defective product");
        returnRequest.setState(state);
        returnRequest.setCreatedAt(LocalDateTime.now());
        returnRequest.setUpdatedAt(LocalDateTime.now());
        return returnRequest;
    }

    // A) POST /returns -> 201 Created
    @Test
    void createReturn_validRequest_returns201() throws Exception {
        UUID returnId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        ReturnRequest returnRequest = createTestReturn(returnId, orderId, ReturnState.REQUESTED);

        when(returnService.createReturn(any(UUID.class), any(String.class)))
            .thenReturn(returnRequest);

        String requestBody = """
            {
                "orderId": "%s",
                "reason": "Defective product"
            }
            """.formatted(orderId);

        mockMvc.perform(post("/returns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(returnId.toString()))
            .andExpect(jsonPath("$.state").value("REQUESTED"));
    }

    // B) GET /returns/{id} -> 200 OK
    @Test
    void getReturn_exists_returns200() throws Exception {
        UUID returnId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        ReturnRequest returnRequest = createTestReturn(returnId, orderId, ReturnState.APPROVED);

        when(returnService.getReturn(returnId)).thenReturn(returnRequest);

        mockMvc.perform(get("/returns/{id}", returnId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(returnId.toString()))
            .andExpect(jsonPath("$.state").value("APPROVED"));
    }

    // C) POST /returns/{id}/state -> 200 OK
    @Test
    void updateReturnState_validRequest_returns200() throws Exception {
        UUID returnId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        ReturnRequest updatedReturn = createTestReturn(returnId, orderId, ReturnState.APPROVED);

        when(returnService.updateReturnState(eq(returnId), eq(ReturnState.APPROVED)))
            .thenReturn(updatedReturn);

        String requestBody = """
            {
                "targetState": "APPROVED"
            }
            """;

        mockMvc.perform(post("/returns/{id}/state", returnId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.state").value("APPROVED"));
    }

    // D) Validation error (empty reason) -> 400
    @Test
    void createReturn_emptyReason_returns400() throws Exception {
        String requestBody = """
            {
                "orderId": "%s",
                "reason": ""
            }
            """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/returns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest());
    }

    // E) ReturnNotFoundException -> 404
    @Test
    void getReturn_notFound_returns404WithProblemDetails() throws Exception {
        UUID returnId = UUID.randomUUID();

        when(returnService.getReturn(returnId))
            .thenThrow(new ReturnNotFoundException("Return not found: " + returnId));

        mockMvc.perform(get("/returns/{id}", returnId))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.detail").value("Return not found: " + returnId));
    }

    // F) InvalidStateTransitionException -> 400
    @Test
    void updateReturnState_invalidTransition_returns400WithProblemDetails() throws Exception {
        UUID returnId = UUID.randomUUID();

        when(returnService.updateReturnState(eq(returnId), eq(ReturnState.COMPLETED)))
            .thenThrow(new InvalidStateTransitionException("Cannot transition return from REQUESTED to COMPLETED"));

        String requestBody = """
            {
                "targetState": "COMPLETED"
            }
            """;

        mockMvc.perform(post("/returns/{id}/state", returnId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("Cannot transition return from REQUESTED to COMPLETED"));
    }

    // G) IllegalArgumentException -> 400
    @Test
    void createReturn_orderNotDelivered_returns400WithProblemDetails() throws Exception {
        UUID orderId = UUID.randomUUID();

        when(returnService.createReturn(any(UUID.class), any(String.class)))
            .thenThrow(new IllegalArgumentException("Return can only be initiated for DELIVERED orders"));

        String requestBody = """
            {
                "orderId": "%s",
                "reason": "Defective"
            }
            """.formatted(orderId);

        mockMvc.perform(post("/returns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.detail").value("Return can only be initiated for DELIVERED orders"));
    }
}
