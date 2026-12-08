package com.loanapp.loanapplication.user;

import com.loanapp.loanapplication.user.model.Address;
import com.loanapp.loanapplication.user.model.User;
import com.loanapp.loanapplication.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class TransactionRollbackTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void setUp() {
        transactionTemplate = new TransactionTemplate(transactionManager);
        userRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        userRepository.deleteAll();
    }

    private User sampleUser(String email) {
        return new User("Test User", email, new BigDecimal("50000"),
                new Address("Jaipur", "Rajasthan", "302001"));
    }

    @Test
    void runtimeExceptionRollsBackEverythingInsideTheTransaction() {
        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
            userRepository.save(sampleUser("rollback@example.com"));
            throw new IllegalStateException("boom");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(userRepository.existsByEmail("rollback@example.com")).isFalse();
    }

    @Test
    void normalCompletionCommitsTheChanges() {
        transactionTemplate.executeWithoutResult(status ->
                userRepository.save(sampleUser("commit@example.com")));

        assertThat(userRepository.existsByEmail("commit@example.com")).isTrue();
    }
}