package com.ada.transferscheduling.controller;

import com.ada.transferscheduling.dto.request.EditScheduledTransferRequest;
import com.ada.transferscheduling.dto.response.TransferResponse;
import com.ada.transferscheduling.entity.TransferStatus;
import com.ada.transferscheduling.exception.GlobalExceptionHandler;
import com.ada.transferscheduling.exception.InvalidTransferException;
import com.ada.transferscheduling.exception.TransferNotFoundException;
import com.ada.transferscheduling.service.TransferService;
import com.ada.transferscheduling.utils.Util;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class TransferControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Mock
    TransferService transferService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        TransferController controller = new TransferController(transferService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldEditTransferSuccessfully() throws Exception {

        EditScheduledTransferRequest editSchedule = EditScheduledTransferRequest.builder()
                .amount(BigDecimal.valueOf(600.00))
                .transferDate(Util.StringToLocalDate("2026-09-15 00:00:00"))
                .build();

        TransferResponse responseMock = TransferResponse.builder()
                .fee(BigDecimal.valueOf(28.20))
                .status(TransferStatus.SCHEDULED)
                .build();

        when(transferService.update(eq(1L), any(EditScheduledTransferRequest.class)))
                .thenReturn(responseMock);


        mockMvc.perform(put("/api/transfers/{id}", 1L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(editSchedule)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fee").value(28.20))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));

        verify(transferService).update(1L, editSchedule);
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownTransfer() throws Exception {

        EditScheduledTransferRequest editSchedule = EditScheduledTransferRequest.builder()
                .amount(BigDecimal.valueOf(600.00))
                .transferDate(Util.StringToLocalDate("2026-09-15 00:00:00"))
                .build();

        when(transferService.update(eq(99L), any(EditScheduledTransferRequest.class)))
                .thenThrow(new TransferNotFoundException(99L));

        mockMvc.perform(put("/api/transfers/{id}", 99L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(editSchedule)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Transfer not found for id: 99"));

        verify(transferService).update(99L, editSchedule);
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingTransferWithInvalidStatus() throws Exception {

        EditScheduledTransferRequest editSchedule = EditScheduledTransferRequest.builder()
                .amount(BigDecimal.valueOf(600.00))
                .transferDate(Util.StringToLocalDate("2026-09-15 00:00:00"))
                .build();

        when(transferService.update(eq(1L), any(EditScheduledTransferRequest.class)))
                .thenThrow(new InvalidTransferException(
                        "Only transfer with SCHEDULED status can be updated, current status is COMPLETED"));

        mockMvc.perform(put("/api/transfers/{id}", 1L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(editSchedule)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Only transfer with SCHEDULED status can be updated, current status is COMPLETED"));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingTransferWithInvalidBody() throws Exception {

        EditScheduledTransferRequest editSchedule = EditScheduledTransferRequest.builder()
                .amount(null)
                .transferDate(Util.StringToLocalDate("2020-01-01 00:00:00"))
                .build();

        mockMvc.perform(put("/api/transfers/{id}", 1L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(editSchedule)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation error"));
    }

}
