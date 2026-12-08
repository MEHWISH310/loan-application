package com.loanapp.loanapplication.demo;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Profile("aop-demo")
public class AdviceTypesAspect {

    @Pointcut("execution(* com.loanapp.loanapplication.demo.AopDemoService.greet(..)) "
            + "|| execution(* com.loanapp.loanapplication.demo.AopDemoService.fail(..))")
    public void greetOrFail() {
    }

    @Around("greetOrFail()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        String name = joinPoint.getSignature().getName();
        System.out.println("[@Around] start " + name);
        try {
            return joinPoint.proceed();
        } finally {
            System.out.println("[@Around] end " + name);
        }
    }

    @Before("greetOrFail()")
    public void before(JoinPoint joinPoint) {
        System.out.println("[@Before] about to run " + joinPoint.getSignature().getName());
    }

    @AfterReturning(pointcut = "greetOrFail()", returning = "result")
    public void afterReturning(Object result) {
        System.out.println("[@AfterReturning] returned: " + result);
    }

    @AfterThrowing(pointcut = "greetOrFail()", throwing = "ex")
    public void afterThrowing(Exception ex) {
        System.out.println("[@AfterThrowing] threw: " + ex.getMessage());
    }

    @After("greetOrFail()")
    public void after() {
        System.out.println("[@After] finally block, always runs");
    }
}