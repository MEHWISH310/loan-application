package com.loanapp.loanapplication.user.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.loanapp.loanapplication.user.api.UserDirectory;
import com.loanapp.loanapplication.user.api.UserServiceUnavailableException;
import com.loanapp.loanapplication.user.api.UserSummary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class RestUserDirectory implements UserDirectory {

    private final RestClient restClient;

    public RestUserDirectory(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public Optional<UserSummary> findSummaryById(Long id) {
        try {
            UserPayload payload = restClient.get()
                    .uri("/api/users/{id}", id)
                    .retrieve()
                    .body(UserPayload.class);
            if (payload == null) {
                return Optional.empty();
            }
            BigDecimal income = payload.monthlyIncome() == null ? BigDecimal.ZERO : payload.monthlyIncome();
            return Optional.of(new UserSummary(payload.id(), payload.fullName(), income));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            throw new UserServiceUnavailableException("user-service call failed: " + e.getMessage(), e);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserPayload(Long id, String fullName, BigDecimal monthlyIncome) {
    }
}