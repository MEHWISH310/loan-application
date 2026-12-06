package com.loanapp.loanapplication.eligibility;

public interface CreditScoreProvider {

    int scoreFor(String applicant);

    String sourceName();
}