package com.loanapp.loanapplication.demo;

import com.loanapp.loanapplication.eligibility.LoanEligibilityService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("demo")
public class DiDemoRunner implements CommandLineRunner {

    private final LoanEligibilityService eligibilityService;
    private final FieldInjectedReport report;
    private final ObjectProvider<TrackingId> trackingIds;
    private final ConfigurableApplicationContext context;

    public DiDemoRunner(LoanEligibilityService eligibilityService,
                        FieldInjectedReport report,
                        ObjectProvider<TrackingId> trackingIds,
                        ConfigurableApplicationContext context) {
        this.eligibilityService = eligibilityService;
        this.report = report;
        this.trackingIds = trackingIds;
        this.context = context;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("=== DI demo ===");
        System.out.println(eligibilityService.evaluate("Mehwish", new BigDecimal("50000")));
        System.out.println(eligibilityService.evaluate("Ravi", new BigDecimal("50000")));
        System.out.println("bureau score for Ravi: " + eligibilityService.bureauScore("Ravi"));
        System.out.println(report.describe());

        LoanEligibilityService again = context.getBean(LoanEligibilityService.class);
        System.out.println("singleton: same instance twice? " + (again == eligibilityService));

        TrackingId first = trackingIds.getObject();
        TrackingId second = trackingIds.getObject();
        System.out.println("prototype: same instance twice? " + (first == second));

        System.out.println("=== end ===");
        context.close();
    }
}