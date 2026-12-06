package com.loanapp.loanapplication.demo;

import com.loanapp.loanapplication.eligibility.LoanProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class LifecycleBean {

    private final LoanProperties properties;

    public LifecycleBean(LoanProperties properties) {
        this.properties = properties;
        System.out.println("[lifecycle] constructor: bean created, LoanProperties injected");
    }

    @PostConstruct
    public void init() {
        System.out.println("[lifecycle] @PostConstruct: init logic runs, maxAmount=" + properties.maxAmount());
    }

    @PreDestroy
    public void cleanup() {
        System.out.println("[lifecycle] @PreDestroy: cleanup before shutdown");
    }
}