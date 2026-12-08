package com.loanapp.loanapplication.user.dto;

import com.loanapp.loanapplication.user.model.Address;
import com.loanapp.loanapplication.user.model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserResponse(Long id,
                           String fullName,
                           String email,
                           BigDecimal monthlyIncome,
                           String city,
                           String state,
                           String pincode,
                           LocalDateTime createdAt) {

    public static UserResponse from(User user) {
        Address address = user.getAddress();
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMonthlyIncome(),
                address == null ? null : address.getCity(),
                address == null ? null : address.getState(),
                address == null ? null : address.getPincode(),
                user.getCreatedAt());
    }
}