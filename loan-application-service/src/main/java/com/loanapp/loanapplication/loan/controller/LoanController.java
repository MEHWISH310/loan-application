package com.loanapp.loanapplication.loan.controller;

import com.loanapp.loanapplication.loan.dto.LoanApplyRequest;
import com.loanapp.loanapplication.loan.dto.LoanResponse;
import com.loanapp.loanapplication.loan.service.LoanApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanApplicationService loanApplicationService;

    public LoanController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> apply(@Valid @RequestBody LoanApplyRequest request) {
        LoanResponse created = loanApplicationService.apply(request);
        URI location = URI.create("/api/loans/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public LoanResponse getLoan(@PathVariable Long id) {
        return loanApplicationService.getById(id);
    }
}