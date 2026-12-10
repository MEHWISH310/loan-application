package com.loanapp.loanapplication.loan.service;

import com.loanapp.loanapplication.loan.domain.LoanApprovalService;
import com.loanapp.loanapplication.loan.domain.LoanApprovalService.ApplicantProfile;
import com.loanapp.loanapplication.loan.domain.LoanApprovalService.Decision;
import com.loanapp.loanapplication.loan.domain.LoanApprovalService.LoanRequest;
import com.loanapp.loanapplication.loan.dto.LoanApplyRequest;
import com.loanapp.loanapplication.loan.dto.LoanResponse;
import com.loanapp.loanapplication.loan.exception.ApplicantNotFoundException;
import com.loanapp.loanapplication.loan.exception.LoanApplicationNotFoundException;
import com.loanapp.loanapplication.loan.model.LoanApplication;
import com.loanapp.loanapplication.loan.model.LoanStatus;
import com.loanapp.loanapplication.loan.repository.LoanApplicationRepository;
import com.loanapp.loanapplication.score.CreditScoreProvider;
import com.loanapp.loanapplication.shared.aop.LogExecutionTime;
import com.loanapp.loanapplication.user.api.UserDirectory;
import com.loanapp.loanapplication.user.api.UserSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanApplicationService {

    private final UserDirectory userDirectory;
    private final CreditScoreProvider creditScoreProvider;
    private final LoanApprovalService approvalService;
    private final LoanApplicationRepository repository;

    public LoanApplicationService(UserDirectory userDirectory,
                                  CreditScoreProvider creditScoreProvider,
                                  LoanApprovalService approvalService,
                                  LoanApplicationRepository repository) {
        this.userDirectory = userDirectory;
        this.creditScoreProvider = creditScoreProvider;
        this.approvalService = approvalService;
        this.repository = repository;
    }

    @LogExecutionTime
    @Transactional
    public LoanResponse apply(LoanApplyRequest request) {
        UserSummary applicant = userDirectory.findSummaryById(request.userId())
                .orElseThrow(() -> new ApplicantNotFoundException(request.userId()));

        int creditScore = creditScoreProvider.scoreFor(applicant.fullName());
        Decision decision = approvalService.evaluate(
                new ApplicantProfile(applicant.monthlyIncome(), creditScore),
                new LoanRequest(request.amount(), request.tenureMonths()));

        String reason = decision.approved()
                ? "All approval criteria met"
                : String.join("; ", decision.reasons());
        LoanStatus status = decision.approved() ? LoanStatus.APPROVED : LoanStatus.REJECTED;

        LoanApplication application = new LoanApplication(
                applicant.id(), request.amount(), request.tenureMonths(),
                decision.monthlyInstallment(), status, reason);
        return LoanResponse.from(repository.save(application));
    }

    @Transactional(readOnly = true)
    public LoanResponse getById(Long id) {
        return repository.findById(id)
                .map(LoanResponse::from)
                .orElseThrow(() -> new LoanApplicationNotFoundException(id));
    }
}