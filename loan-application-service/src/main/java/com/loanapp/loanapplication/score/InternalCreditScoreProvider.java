package com.loanapp.loanapplication.score;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class InternalCreditScoreProvider implements CreditScoreProvider {

    @Override
    public int scoreFor(String applicant) {
        return 600 + (applicant.length() * 10);
    }

    @Override
    public String sourceName() {
        return "internal";
    }
}