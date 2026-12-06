package com.loanapp.loanapplication.demo;

import com.loanapp.loanapplication.eligibility.LoanProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class FieldInjectedReport {

    @Autowired
    private LoanProperties properties;

    public String describe() {
        return "field-injected report sees maxAmount=" + properties.maxAmount();
    }
}