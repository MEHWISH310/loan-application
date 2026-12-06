package com.loanapp.loanapplication.eligibility;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "loan")
public record LoanProperties(BigDecimal maxAmount, int minCreditScore, double interestRate) {
}