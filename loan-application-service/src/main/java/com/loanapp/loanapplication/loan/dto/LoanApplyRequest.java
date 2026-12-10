package com.loanapp.loanapplication.loan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record LoanApplyRequest(
        @NotNull(message = "userId is required")
        Long userId,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be positive")
        BigDecimal amount,

        @Min(value = 6, message = "tenureMonths must be at least 6")
        @Max(value = 120, message = "tenureMonths must be at most 120")
        int tenureMonths) {
}