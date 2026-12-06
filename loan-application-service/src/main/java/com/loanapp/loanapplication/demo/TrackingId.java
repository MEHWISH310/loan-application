package com.loanapp.loanapplication.demo;

import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Scope("prototype")
@Profile("demo")
public class TrackingId {

    private final String value = UUID.randomUUID().toString().substring(0, 8);

    public String value() {
        return value;
    }
}