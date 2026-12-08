package com.loanapp.loanapplication.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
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
class UserApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    private String userJson(String email) {
        return """
                {"fullName":"Priya Nair","email":"%s","monthlyIncome":72000,"city":"Jaipur","state":"Rajasthan","pincode":"302001"}
                """.formatted(email);
    }

    @Test
    void createUserReturns201WithLocationAndNormalizedEmail() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("Priya@Example.com")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("priya@example.com"))
                .andExpect(jsonPath("$.city").value("Jaipur"));
    }

    @Test
    void getUserByIdReturnsTheCreatedUser() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("asha@example.com")))
                .andExpect(status().isCreated())
                .andReturn();
        String location = created.getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Priya Nair"))
                .andExpect(jsonPath("$.email").value("asha@example.com"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("dup@example.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson("dup@example.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("A user with email dup@example.com already exists"));
    }

    @Test
    void invalidBodyReturns400WithFieldErrors() throws Exception {
        String invalid = """
                {"fullName":"X","email":"not-an-email","monthlyIncome":-5,"city":"Jaipur","state":"Rajasthan","pincode":"12"}
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("email must be valid"))
                .andExpect(jsonPath("$.errors.monthlyIncome").value("monthlyIncome must not be negative"))
                .andExpect(jsonPath("$.errors.pincode").value("pincode must be 6 digits"))
                .andExpect(jsonPath("$.errors.fullName").doesNotExist());
    }

    @Test
    void unknownIdReturns404() throws Exception {
        mockMvc.perform(get("/api/users/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("User not found with id: 99999"));
    }
}