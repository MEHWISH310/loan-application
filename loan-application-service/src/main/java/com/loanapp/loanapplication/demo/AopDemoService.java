package com.loanapp.loanapplication.demo;

import com.loanapp.loanapplication.shared.aop.LogExecutionTime;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("aop-demo")
public class AopDemoService implements Greeter {

    @Override
    public String greet(String name) {
        System.out.println("   [target] greet running");
        return "Hello, " + name;
    }

    @Override
    public void fail() {
        System.out.println("   [target] fail running");
        throw new IllegalStateException("something went wrong");
    }

    @Override
    public String outer() {
        System.out.println("   [target] outer running, now calling this.inner()");
        return inner();
    }

    @Override
    @LogExecutionTime
    public String inner() {
        System.out.println("   [target] inner running");
        return "inner done";
    }
}