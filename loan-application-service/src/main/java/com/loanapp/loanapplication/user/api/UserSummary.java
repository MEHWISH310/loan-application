package com.loanapp.loanapplication.user.api;

import java.math.BigDecimal;

public record UserSummary(Long id, String fullName, BigDecimal monthlyIncome) {
}