package com.loanapp.loanapplication.loan.domain;

import com.loanapp.loanapplication.eligibility.LoanProperties;
import com.loanapp.loanapplication.loan.domain.LoanApprovalService.ApplicantProfile;
import com.loanapp.loanapplication.loan.domain.LoanApprovalService.Decision;
import com.loanapp.loanapplication.loan.domain.LoanApprovalService.LoanRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoanApprovalServiceTest {

    private final LoanApprovalService service =
            new LoanApprovalService(new LoanProperties(new BigDecimal("500000"), 650, 0.105));

    private final LoanApprovalService zeroRateService =
            new LoanApprovalService(new LoanProperties(new BigDecimal("500000"), 650, 0.0));

    private ApplicantProfile applicant(String monthlyIncome, int creditScore) {
        return new ApplicantProfile(new BigDecimal(monthlyIncome), creditScore);
    }

    private LoanRequest request(String amount, int tenureMonths) {
        return new LoanRequest(new BigDecimal(amount), tenureMonths);
    }

    @Test
    void approvesWhenAllRulesPass() {
        Decision decision = service.evaluate(applicant("72000", 700), request("200000", 24));

        assertThat(decision.approved()).isTrue();
        assertThat(decision.reasons()).isEmpty();
        assertThat(decision.monthlyInstallment()).isEqualByComparingTo("9275.21");
    }

    @Test
    void rejectsWhenCreditScoreIsBelowMinimum() {
        Decision decision = service.evaluate(applicant("72000", 630), request("100000", 24));

        assertThat(decision.approved()).isFalse();
        assertThat(decision.reasons()).containsExactly("Credit score 630 is below the minimum of 650");
    }

    @Test
    void rejectsWhenAmountIsAboveMaximum() {
        Decision decision = service.evaluate(applicant("200000", 700), request("600000", 24));

        assertThat(decision.approved()).isFalse();
        assertThat(decision.reasons()).containsExactly("Requested amount 600000 is above the maximum of 500000");
    }

    @Test
    void rejectsWhenInstallmentIsAboveFortyPercentOfIncome() {
        Decision decision = service.evaluate(applicant("72000", 700), request("450000", 12));

        assertThat(decision.approved()).isFalse();
        assertThat(decision.reasons())
                .containsExactly("Monthly installment 39666.87 is above 40% of monthly income (28800.00)");
    }

    @Test
    void collectsEveryFailedRuleInsteadOfStoppingAtTheFirst() {
        Decision decision = service.evaluate(applicant("20000", 600), request("600000", 24));

        assertThat(decision.approved()).isFalse();
        assertThat(decision.reasons()).hasSize(3);
    }

    @Test
    void approvesWhenScoreAndAmountSitExactlyOnTheLimits() {
        Decision decision = service.evaluate(applicant("200000", 650), request("500000", 60));

        assertThat(decision.approved()).isTrue();
    }

    @Test
    void approvesWhenInstallmentEqualsFortyPercentOfIncomeExactly() {
        Decision decision = zeroRateService.evaluate(applicant("25000", 700), request("120000", 12));

        assertThat(decision.monthlyInstallment()).isEqualByComparingTo("10000.00");
        assertThat(decision.approved()).isTrue();
    }

    @Test
    void installmentMatchesTheStandardEmiFormula() {
        assertThat(service.monthlyInstallment(new BigDecimal("200000"), 24)).isEqualByComparingTo("9275.21");
        assertThat(service.monthlyInstallment(new BigDecimal("450000"), 12)).isEqualByComparingTo("39666.87");
    }

    @Test
    void zeroInterestRateSplitsThePrincipalEvenly() {
        assertThat(zeroRateService.monthlyInstallment(new BigDecimal("120000"), 12))
                .isEqualByComparingTo("10000.00");
    }

    @Test
    void rejectsNonPositiveTenure() {
        assertThatThrownBy(() -> service.monthlyInstallment(new BigDecimal("1000"), 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tenure");
    }

    @Test
    void rejectsNonPositivePrincipal() {
        assertThatThrownBy(() -> service.monthlyInstallment(BigDecimal.ZERO, 12))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("principal");
    }
}