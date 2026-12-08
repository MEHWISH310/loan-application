package com.loanapp.loanapplication.shared.aop;

import com.loanapp.loanapplication.user.service.UserService;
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
    private UserService userService;

    @Test
    void userServiceIsWrappedInAProxy() {
        assertThat(AopUtils.isAopProxy(userService)).isTrue();
    }

    @Test
    void userServiceProxyIsCglibBecauseItHasNoInterface() {
        assertThat(AopUtils.isCglibProxy(userService)).isTrue();
    }
}