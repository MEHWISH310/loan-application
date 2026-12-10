package com.loanapp.loanapplication.loan.controller;

import com.loanapp.loanapplication.loan.exception.ApplicantNotFoundException;
import com.loanapp.loanapplication.loan.exception.LoanApplicationNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.loanapp.loanapplication.loan")
public class LoanExceptionHandler {

    @ExceptionHandler(ApplicantNotFoundException.class)
    public ProblemDetail handleApplicantNotFound(ApplicantNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(LoanApplicationNotFoundException.class)
    public ProblemDetail handleLoanNotFound(LoanApplicationNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}