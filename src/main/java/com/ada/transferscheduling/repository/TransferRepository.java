package com.ada.transferscheduling.repository;

import com.ada.transferscheduling.entity.Transfer;
import com.ada.transferscheduling.entity.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    @Query("SELECT t FROM Transfer t WHERE t.transferDate BETWEEN :start AND :end AND t.status = :status")
    List<Transfer> findByTransferDateBetweenAndStatus(
            @Param("start") LocalDateTime startDate,
            @Param("end") LocalDateTime endDate,
            @Param("status") TransferStatus status);
}
