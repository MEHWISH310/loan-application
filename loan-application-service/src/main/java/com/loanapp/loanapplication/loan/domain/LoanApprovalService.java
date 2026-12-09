package com.loanapp.loanapplication.loan.domain;

import com.loanapp.loanapplication.eligibility.LoanProperties;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanApprovalService {

    private static final BigDecimal MAX_INSTALLMENT_SHARE_OF_INCOME = new BigDecimal("0.40");
    private static final MathContext MATH = MathContext.DECIMAL128;

    private final LoanProperties properties;

    public LoanApprovalService(LoanProperties properties) {
        this.properties = properties;
    }

    public Decision evaluate(ApplicantProfile applicant, LoanRequest request) {
        BigDecimal installment = monthlyInstallment(request.amount(), request.tenureMonths());
        List<String> reasons = new ArrayList<>();

        if (applicant.creditScore() < properties.minCreditScore()) {
            reasons.add("Credit score " + applicant.creditScore()
                    + " is below the minimum of " + properties.minCreditScore());
        }
        if (request.amount().compareTo(properties.maxAmount()) > 0) {
            reasons.add("Requested amount " + request.amount()
                    + " is above the maximum of " + properties.maxAmount());
        }
        BigDecimal affordable = applicant.monthlyIncome()
                .multiply(MAX_INSTALLMENT_SHARE_OF_INCOME)
                .setScale(2, RoundingMode.HALF_UP);
        if (installment.compareTo(affordable) > 0) {
            reasons.add("Monthly installment " + installment
                    + " is above 40% of monthly income (" + affordable + ")");
        }
        return new Decision(reasons.isEmpty(), List.copyOf(reasons), installment);
    }

    public BigDecimal monthlyInstallment(BigDecimal principal, int months) {
        if (principal.signum() <= 0) {
            throw new IllegalArgumentException("principal must be positive");
        }
        if (months <= 0) {
            throw new IllegalArgumentException("tenure must be positive");
        }
        BigDecimal monthlyRate = BigDecimal.valueOf(properties.interestRate())
                .divide(BigDecimal.valueOf(12), MATH);
        if (monthlyRate.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        }
        BigDecimal growth = BigDecimal.ONE.add(monthlyRate).pow(months, MATH);
        BigDecimal installment = principal.multiply(monthlyRate, MATH)
                .multiply(growth, MATH)
                .divide(growth.subtract(BigDecimal.ONE), MATH);
        return installment.setScale(2, RoundingMode.HALF_UP);
    }

    public record ApplicantProfile(BigDecimal monthlyIncome, int creditScore) {
    }

    public record LoanRequest(BigDecimal amount, int tenureMonths) {
    }

    public record Decision(boolean approved, List<String> reasons, BigDecimal monthlyInstallment) {
    }
}