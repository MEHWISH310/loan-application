package com.loanapp.loanapplication.loan.controller;

import com.loanapp.loanapplication.loan.exception.ApplicantNotFoundException;
import com.loanapp.loanapplication.loan.exception.LoanApplicationNotFoundException;
import com.loanapp.loanapplication.user.api.UserServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.loanapp.loanapplication.loan")
public class LoanExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(LoanExceptionHandler.class);

    @ExceptionHandler(ApplicantNotFoundException.class)
    public ProblemDetail handleApplicantNotFound(ApplicantNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(LoanApplicationNotFoundException.class)
    public ProblemDetail handleLoanNotFound(LoanApplicationNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(UserServiceUnavailableException.class)
    public ProblemDetail handleUserServiceUnavailable(UserServiceUnavailableException ex) {
        log.warn("user-service is unavailable: {}", ex.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "User service is currently unavailable, please retry later");
    }
}