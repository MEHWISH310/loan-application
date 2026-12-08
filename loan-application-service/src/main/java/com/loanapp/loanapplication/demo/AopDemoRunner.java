package com.loanapp.loanapplication.demo;

import org.springframework.aop.support.AopUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("aop-demo")
public class AopDemoRunner implements CommandLineRunner {

    private final Greeter greeter;
    private final ConfigurableApplicationContext context;

    public AopDemoRunner(Greeter greeter, ConfigurableApplicationContext context) {
        this.greeter = greeter;
        this.context = context;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("=== AOP demo ===");
        System.out.println("bean class: " + greeter.getClass().getSimpleName());
        System.out.println("isAopProxy: " + AopUtils.isAopProxy(greeter));
        System.out.println("isCglibProxy: " + AopUtils.isCglibProxy(greeter));
        System.out.println("isJdkDynamicProxy: " + AopUtils.isJdkDynamicProxy(greeter));

        System.out.println();
        System.out.println("--- greet (success path) ---");
        System.out.println("caller got: " + greeter.greet("Mehwish"));

        System.out.println();
        System.out.println("--- fail (exception path) ---");
        try {
            greeter.fail();
        } catch (IllegalStateException ex) {
            System.out.println("caller caught: " + ex.getMessage());
        }

        System.out.println();
        System.out.println("--- inner() called through the proxy: timing advice runs ---");
        greeter.inner();
        System.out.println("--- end of inner() ---");

        System.out.println();
        System.out.println("--- outer() calls this.inner(): proxy is bypassed, no timing line ---");
        greeter.outer();
        System.out.println("--- end of outer() ---");

        System.out.println("=== end ===");
        context.close();
    }
}