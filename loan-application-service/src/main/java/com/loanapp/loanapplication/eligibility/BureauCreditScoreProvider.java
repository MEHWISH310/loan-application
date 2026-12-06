package com.loanapp.loanapplication.eligibility;

import org.springframework.stereotype.Component;

@Component("bureau")
public class BureauCreditScoreProvider implements CreditScoreProvider {

    @Override
    public int scoreFor(String applicant) {
        return 650 + (applicant.length() * 15);
    }

    @Override
    public String sourceName() {
        return "bureau";
    }
}