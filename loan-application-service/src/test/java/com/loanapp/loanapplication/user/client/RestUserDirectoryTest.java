package com.loanapp.loanapplication.user.client;

import com.loanapp.loanapplication.user.api.UserServiceUnavailableException;
import com.loanapp.loanapplication.user.api.UserSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.ConnectException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestUserDirectoryTest {

    private MockRestServiceServer server;
    private RestUserDirectory directory;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://user-service.test");
        server = MockRestServiceServer.bindTo(builder).build();
        directory = new RestUserDirectory(builder.build());
    }

    @Test
    void returnsSummaryWhenUserServiceFindsTheUser() {
        server.expect(requestTo("http://user-service.test/api/users/7"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":7,"fullName":"Priya Nair","email":"priya@example.com","monthlyIncome":72000,
                         "city":"Jaipur","state":"Rajasthan","pincode":"302001","createdAt":"2026-12-10T10:00:00"}
                        """, MediaType.APPLICATION_JSON));

        Optional<UserSummary> summary = directory.findSummaryById(7L);

        assertThat(summary).isPresent();
        assertThat(summary.get().id()).isEqualTo(7L);
        assertThat(summary.get().fullName()).isEqualTo("Priya Nair");
        assertThat(summary.get().monthlyIncome()).isEqualByComparingTo("72000");
        server.verify();
    }

    @Test
    void treatsMissingIncomeAsZero() {
        server.expect(requestTo("http://user-service.test/api/users/8"))
                .andRespond(withSuccess("{\"id\":8,\"fullName\":\"Raj\"}", MediaType.APPLICATION_JSON));

        Optional<UserSummary> summary = directory.findSummaryById(8L);

        assertThat(summary).isPresent();
        assertThat(summary.get().monthlyIncome()).isEqualByComparingTo("0");
    }

    @Test
    void returnsEmptyWhenUserServiceAnswers404() {
        server.expect(requestTo("http://user-service.test/api/users/99"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThat(directory.findSummaryById(99L)).isEmpty();
    }

    @Test
    void throwsUnavailableWhenUserServiceFails() {
        server.expect(requestTo("http://user-service.test/api/users/5"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> directory.findSummaryById(5L))
                .isInstanceOf(UserServiceUnavailableException.class);
    }

    @Test
    void throwsUnavailableWhenTheConnectionFails() {
        server.expect(requestTo("http://user-service.test/api/users/6"))
                .andRespond(request -> {
                    throw new ConnectException("connection refused");
                });

        assertThatThrownBy(() -> directory.findSummaryById(6L))
                .isInstanceOf(UserServiceUnavailableException.class);
    }
}