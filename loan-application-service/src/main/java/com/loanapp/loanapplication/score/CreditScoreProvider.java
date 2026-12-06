package com.loanapp.loanapplication.score;

public interface CreditScoreProvider {

    int scoreFor(String applicant);

    String sourceName();
}