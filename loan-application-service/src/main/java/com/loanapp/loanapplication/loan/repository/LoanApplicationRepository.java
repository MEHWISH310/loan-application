package com.loanapp.loanapplication.loan.repository;

import com.loanapp.loanapplication.loan.model.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
}