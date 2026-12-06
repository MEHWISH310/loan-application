package com.loanapp.loanapplication.eligibility;

import com.loanapp.loanapplication.score.CreditScoreProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class LoanEligibilityService {

    private final CreditScoreProvider primaryProvider;
    private final CreditScoreProvider bureauProvider;
    private final LoanProperties properties;
    private final InterestCalculator interestCalculator;

    public LoanEligibilityService(CreditScoreProvider primaryProvider,
                                  @Qualifier("bureau") CreditScoreProvider bureauProvider,
                                  LoanProperties properties,
                                  InterestCalculator interestCalculator) {
        this.primaryProvider = primaryProvider;
        this.bureauProvider = bureauProvider;
        this.properties = properties;
        this.interestCalculator = interestCalculator;
    }

    public String evaluate(String applicant, BigDecimal amount) {
        int score = primaryProvider.scoreFor(applicant);
        boolean scoreOk = score >= properties.minCreditScore();
        boolean amountOk = amount.compareTo(properties.maxAmount()) <= 0;
        String decision = scoreOk && amountOk ? "ELIGIBLE" : "NOT ELIGIBLE";
        return applicant + ": " + decision + " (score " + score + " from " + primaryProvider.sourceName()
                + ", yearly interest " + interestCalculator.yearlyInterest(amount) + ")";
    }

    public int bureauScore(String applicant) {
        return bureauProvider.scoreFor(applicant);
    }
}