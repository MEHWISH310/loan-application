package com.loanapp.loanapplication.user.service;

import com.loanapp.loanapplication.user.api.UserDirectory;
import com.loanapp.loanapplication.user.api.UserSummary;
import com.loanapp.loanapplication.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class UserDirectoryService implements UserDirectory {

    private final UserRepository userRepository;

    public UserDirectoryService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserSummary> findSummaryById(Long id) {
        return userRepository.findById(id)
                .map(user -> new UserSummary(
                        user.getId(),
                        user.getFullName(),
                        user.getMonthlyIncome() == null ? BigDecimal.ZERO : user.getMonthlyIncome()));
    }
}