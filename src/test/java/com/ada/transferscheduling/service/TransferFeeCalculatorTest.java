package com.ada.transferscheduling.service;

import com.ada.transferscheduling.exception.InvalidTransferException;
import com.ada.transferscheduling.service.TransferFeeCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransferFeeCalculatorTest {

    private final TransferFeeCalculator calculator = new TransferFeeCalculator();

    @ParameterizedTest
    @CsvSource({
            "1000, 0, 25.00",    // same day → 2.5%
            "1000, 5, 10.00",    // 1-10 days → R$10
            "1000, 15, 82.00",   // 11-20 → 8.2%
            "1000, 25, 69.00",   // 21-30 → 6.9%
            "1000, 35, 47.00",   // 31-40 → 4.7%
            "1000, 45, 17.00"    // 41-50 → 1.7%
    })
    void shouldCalculateFeeCorrectly(BigDecimal amount, long days, BigDecimal expectedFee) {
        LocalDateTime scheduled = LocalDateTime.of(2026, 8, 20, 10, 0);
        LocalDateTime transfer = scheduled.plusDays(days);
        BigDecimal fee = calculator.calculate(amount, scheduled, transfer);
        assertThat(fee).isEqualByComparingTo(expectedFee);
    }

    @Test
    void shouldThrowExceptionWhenMoreThan50Days() {
        LocalDateTime scheduled = LocalDateTime.of(2026, 8, 20, 10, 0);
        LocalDateTime transfer = scheduled.plusDays(51);
        assertThatThrownBy(() -> calculator.calculate(BigDecimal.TEN, scheduled, transfer))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("Cannot schedule a transfer more than 50 days");
    }
}