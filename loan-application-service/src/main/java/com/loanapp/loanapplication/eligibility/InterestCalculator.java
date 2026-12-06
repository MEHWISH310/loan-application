package com.loanapp.loanapplication.eligibility;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class InterestCalculator {

    private final double annualRate;

    public InterestCalculator(double annualRate) {
        this.annualRate = annualRate;
    }

    public BigDecimal yearlyInterest(BigDecimal principal) {
        return principal.multiply(BigDecimal.valueOf(annualRate)).setScale(2, RoundingMode.HALF_UP);
    }
}