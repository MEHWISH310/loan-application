package com.loanapp.userservice.service;

import com.loanapp.userservice.dto.CreateUserRequest;
import com.loanapp.userservice.dto.UserResponse;
import com.loanapp.userservice.exception.DuplicateEmailException;
import com.loanapp.userservice.exception.UserNotFoundException;
import com.loanapp.userservice.model.Address;
import com.loanapp.userservice.model.User;
import com.loanapp.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        Address address = new Address(request.city().trim(), request.state().trim(), request.pincode());
        User user = new User(request.fullName().trim(), email, request.monthlyIncome(), address);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}