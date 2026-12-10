package com.loanapp.loanapplication.loan.dto;

import com.loanapp.loanapplication.loan.model.LoanApplication;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanResponse(Long id,
                           Long applicantUserId,
                           BigDecimal requestedAmount,
                           int tenureMonths,
                           BigDecimal monthlyInstallment,
                           String status,
                           String decisionReason,
                           LocalDateTime createdAt) {

    public static LoanResponse from(LoanApplication application) {
        return new LoanResponse(
                application.getId(),
                application.getApplicantUserId(),
                application.getRequestedAmount(),
                application.getTenureMonths(),
                application.getMonthlyInstallment(),
                application.getStatus().name(),
                application.getDecisionReason(),
                application.getCreatedAt());
    }
}