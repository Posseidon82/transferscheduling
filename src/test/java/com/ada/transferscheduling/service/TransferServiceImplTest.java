package com.ada.transferscheduling.service;

import com.ada.transferscheduling.dto.request.EditScheduledTransferRequest;
import com.ada.transferscheduling.dto.request.ScheduleTransferRequest;
import com.ada.transferscheduling.dto.response.TransferResponse;
import com.ada.transferscheduling.entity.Transfer;
import com.ada.transferscheduling.entity.TransferStatus;
import com.ada.transferscheduling.exception.InvalidTransferException;
import com.ada.transferscheduling.exception.TransferNotFoundException;
import com.ada.transferscheduling.mapper.TransferMapper;
import com.ada.transferscheduling.repository.AccountRepository;
import com.ada.transferscheduling.repository.TransferRepository;
import com.ada.transferscheduling.service.TransferFeeCalculator;
import com.ada.transferscheduling.service.impl.TransferServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceImplTest {

    @Mock private TransferRepository transferRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private TransferMapper transferMapper;
    @Mock private TransferFeeCalculator feeCalculator;

    @InjectMocks
    private TransferServiceImpl service;

    @Test
    void shouldScheduleTransferSuccessfully() {
        // given
        ScheduleTransferRequest request = ScheduleTransferRequest.builder()
                .sourceAccount("11111-1")
                .destinationAccount("22222-2")
                .amount(new BigDecimal("500"))
                .transferDate(LocalDateTime.now().plusDays(10))
                .build();
        when(accountRepository.existsByAccountNumber("11111-1")).thenReturn(true);
        when(accountRepository.existsByAccountNumber("22222-2")).thenReturn(true);
        when(feeCalculator.calculate(any(), any(), any())).thenReturn(BigDecimal.TEN);

        Transfer entity = new Transfer();
        entity.setId(1L);
        when(transferMapper.toEntity(request)).thenReturn(entity);
        when(transferRepository.save(any(Transfer.class))).thenReturn(entity);
        when(transferMapper.toResponse(entity)).thenReturn(TransferResponse.builder().id(1L).build());

        // when
        TransferResponse response = service.schedule(request);

        // then
        assertThat(response.getId()).isEqualTo(1L);
        verify(transferRepository).save(any(Transfer.class));
    }

    @Test
    void shouldCancelScheduledTransferBeforeDate() {
        Transfer transfer = Transfer.builder()
                .id(1L)
                .status(TransferStatus.SCHEDULED)
                .transferDate(LocalDateTime.now().plusDays(1))
                .build();
        when(transferRepository.findById(1L)).thenReturn(Optional.of(transfer));
        when(transferRepository.save(any())).thenReturn(transfer);
        when(transferMapper.toResponse(any())).thenReturn(TransferResponse.builder().status(TransferStatus.CANCELLED).build());

        TransferResponse response = service.cancel(1L);
        assertThat(response.getStatus()).isEqualTo(TransferStatus.CANCELLED);
        verify(transferRepository).save(transfer);
    }

    @Test
    void shouldThrowWhenCancellingCompletedTransfer() {
        Transfer transfer = Transfer.builder()
                .status(TransferStatus.COMPLETED)
                .transferDate(LocalDateTime.now().plusDays(1))
                .build();
        when(transferRepository.findById(1L)).thenReturn(Optional.of(transfer));

        assertThatThrownBy(() -> service.cancel(1L))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("Only transfers with status SCHEDULED can be cancelled");
    }

    @Test
    void shouldThrowWhenUpdateNonScheduledTransfer() {
        Transfer transfer = Transfer.builder()
                .status(TransferStatus.COMPLETED)
                .build();
        when(transferRepository.findById(1L)).thenReturn(Optional.of(transfer));

        EditScheduledTransferRequest request = new EditScheduledTransferRequest();
        assertThatThrownBy(() -> service.update(1L, request))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("Only transfer with SCHEDULED status can be updated");
    }

    @Test
    void shouldFindTransfersByDateRangeAndStatus() {
        // given
        LocalDateTime start = LocalDateTime.of(2026, 8, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 8, 31, 23, 59);
        TransferStatus status = TransferStatus.SCHEDULED;
        List<Transfer> mockList = Collections.singletonList(new Transfer());
        when(transferRepository.findByTransferDateBetweenAndStatus(any(), any(), any()))
                .thenReturn(mockList);
        when(transferMapper.toResponseList(mockList)).thenReturn(Collections.emptyList());

        // when
        List<TransferResponse> result = service.findByDateRangeAndStatus(start, end, status);

        // then
        assertThat(result).isNotNull();
        verify(transferRepository).findByTransferDateBetweenAndStatus(start, end, status);
    }
}