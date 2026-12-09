package com.loanapp.loanapplication.user.api;

import java.util.Optional;

public interface UserDirectory {

    Optional<UserSummary> findSummaryById(Long id);
}