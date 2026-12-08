package com.loanapp.loanapplication.shared.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExecutionTimeAspect {

    private static final Logger log = LoggerFactory.getLogger(ExecutionTimeAspect.class);

    @Around("@annotation(com.loanapp.loanapplication.shared.aop.LogExecutionTime)")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long millis = (System.nanoTime() - start) / 1_000_000;
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            log.info("{}.{} took {} ms", signature.getDeclaringType().getSimpleName(), signature.getName(), millis);
        }
    }
}