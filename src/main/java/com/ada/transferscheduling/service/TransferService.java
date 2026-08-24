package com.ada.transferscheduling.service;

import com.ada.transferscheduling.dto.request.EditScheduledTransferRequest;
import com.ada.transferscheduling.dto.request.ScheduleTransferRequest;
import com.ada.transferscheduling.dto.response.TransferResponse;
import com.ada.transferscheduling.entity.TransferStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface TransferService {

    TransferResponse schedule(ScheduleTransferRequest request);

    List<TransferResponse> findAll();

    TransferResponse findById(Long id);

    TransferResponse cancel(Long id);

    TransferResponse update(Long id, EditScheduledTransferRequest editScheduled);

    List<TransferResponse> findByDateRangeAndStatus(LocalDateTime startDate, LocalDateTime endDate, TransferStatus status);
}
