package com.loanapp.loanapplication.eligibility;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(LoanProperties.class)
public class EligibilityConfig {

    @Bean
    public InterestCalculator interestCalculator(LoanProperties properties) {
        return new InterestCalculator(properties.interestRate());
    }
}