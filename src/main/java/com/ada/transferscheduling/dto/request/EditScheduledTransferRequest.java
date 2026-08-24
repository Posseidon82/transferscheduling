package com.ada.transferscheduling.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@Schema(description = "Data required to edit a transfer")
public class EditScheduledTransferRequest {

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    @Schema(description = "Transfer amount", example = "1000.00")
    private BigDecimal amount;

    @NotNull(message = "transfer date is required")
    @FutureOrPresent(message = "transfer date cannot be in the past")
    @Schema(description = "Date and time the transfer should take place", example = "2026-09-01T10:00:00")
    private LocalDateTime transferDate;


}
