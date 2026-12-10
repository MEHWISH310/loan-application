package com.loanapp.loanapplication.user.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "user-service")
public record UserServiceProperties(String baseUrl, Duration connectTimeout, Duration readTimeout) {
}