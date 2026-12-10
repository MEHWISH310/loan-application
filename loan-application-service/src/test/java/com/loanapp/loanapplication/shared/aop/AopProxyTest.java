package com.loanapp.loanapplication.shared.aop;

import com.loanapp.loanapplication.loan.service.LoanApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AopProxyTest {

    @Autowired
    private LoanApplicationService loanApplicationService;

    @Test
    void loanApplicationServiceIsWrappedInAProxy() {
        assertThat(AopUtils.isAopProxy(loanApplicationService)).isTrue();
    }

    @Test
    void loanApplicationServiceProxyIsCglibBecauseItHasNoInterface() {
        assertThat(AopUtils.isCglibProxy(loanApplicationService)).isTrue();
    }
}