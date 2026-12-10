package com.loanapp.loanapplication.loan;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LoanApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    private Long createUser(String fullName, String email, String monthlyIncome) throws Exception {
        String body = """
                {"fullName":"%s","email":"%s","monthlyIncome":%s,"city":"Jaipur","state":"Rajasthan","pincode":"302001"}
                """.formatted(fullName, email, monthlyIncome);
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        String location = result.getResponse().getHeader("Location");
        return Long.valueOf(location.substring(location.lastIndexOf('/') + 1));
    }

    private ResultActions applyForLoan(Long userId, String amount, int tenureMonths) throws Exception {
        String body = """
                {"userId":%s,"amount":%s,"tenureMonths":%d}
                """.formatted(userId, amount, tenureMonths);
        return mockMvc.perform(post("/api/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void approvesApplicantWhoMeetsEveryRule() throws Exception {
        Long userId = createUser("Priya Nair", "priya.loan@example.com", "72000");

        applyForLoan(userId, "200000", 24)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.monthlyInstallment").value(9275.21))
                .andExpect(jsonPath("$.decisionReason").value("All approval criteria met"))
                .andExpect(jsonPath("$.applicantUserId").value(userId));
    }

    @Test
    void rejectsApplicantWithLowCreditScoreButStillRecordsTheApplication() throws Exception {
        Long userId = createUser("Raj", "raj.loan@example.com", "72000");

        applyForLoan(userId, "100000", 24)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.decisionReason").value("Credit score 630 is below the minimum of 650"));
    }

    @Test
    void rejectsWhenInstallmentIsTooHighForTheIncome() throws Exception {
        Long userId = createUser("Priya Nair", "priya.emi@example.com", "72000");

        applyForLoan(userId, "450000", 12)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.decisionReason")
                        .value("Monthly installment 39666.87 is above 40% of monthly income (28800.00)"));
    }

    @Test
    void rejectsWhenAmountIsAboveTheMaximum() throws Exception {
        Long userId = createUser("Priya Nair", "priya.max@example.com", "72000");

        applyForLoan(userId, "600000", 24)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.decisionReason")
                        .value("Requested amount 600000 is above the maximum of 500000"));
    }

    @Test
    void savedApplicationCanBeReadBackById() throws Exception {
        Long userId = createUser("Priya Nair", "priya.get@example.com", "72000");
        MvcResult created = applyForLoan(userId, "200000", 24)
                .andExpect(status().isCreated())
                .andReturn();
        String location = created.getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.applicantUserId").value(userId))
                .andExpect(jsonPath("$.tenureMonths").value(24));
    }

    @Test
    void unknownApplicantReturns404() throws Exception {
        applyForLoan(999999L, "100000", 24)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Applicant not found with user id: 999999"));
    }

    @Test
    void unknownLoanReturns404() throws Exception {
        mockMvc.perform(get("/api/loans/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Loan application not found with id: 999999"));
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":-1,\"tenureMonths\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.userId").value("userId is required"))
                .andExpect(jsonPath("$.errors.amount").value("amount must be positive"))
                .andExpect(jsonPath("$.errors.tenureMonths").value("tenureMonths must be at least 6"));
    }
}