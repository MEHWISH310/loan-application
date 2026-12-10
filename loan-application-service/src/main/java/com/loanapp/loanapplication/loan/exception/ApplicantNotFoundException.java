package com.loanapp.loanapplication.loan.exception;

public class ApplicantNotFoundException extends RuntimeException {

    public ApplicantNotFoundException(Long userId) {
        super("Applicant not found with user id: " + userId);
    }
}