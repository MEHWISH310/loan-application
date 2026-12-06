package com.loanapp.loanapplication.demo;

import com.loanapp.loanapplication.user.model.Address;
import com.loanapp.loanapplication.user.model.User;
import com.loanapp.loanapplication.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("jpa-demo")
public class JpaDemoRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ConfigurableApplicationContext context;

    public JpaDemoRunner(UserRepository userRepository, ConfigurableApplicationContext context) {
        this.userRepository = userRepository;
        this.context = context;
    }

    @Override
    public void run(String... args) {
        userRepository.deleteAll();
        userRepository.saveAll(List.of(
                new User("Asha Verma", "asha@example.com", new BigDecimal("85000"),
                        new Address("Jaipur", "Rajasthan", "302001")),
                new User("Ravi Kumar", "ravi@example.com", new BigDecimal("45000"),
                        new Address("Jaipur", "Rajasthan", "302017")),
                new User("Meera Iyer", "meera@example.com", new BigDecimal("120000"),
                        new Address("Chennai", "Tamil Nadu", "600001")),
                new User("Arjun Singh", "arjun@example.com", new BigDecimal("60000"),
                        new Address("Jodhpur", "Rajasthan", "342001"))));

        System.out.println();
        System.out.println("=== JPA demo ===");
        System.out.println("count: " + userRepository.count());
        System.out.println("findByEmail: "
                + userRepository.findByEmail("ravi@example.com").map(User::getFullName).orElse("none"));
        System.out.println("existsByEmail(nobody): " + userRepository.existsByEmail("nobody@example.com"));
        System.out.println("city jaipur: " + sortedNames(userRepository.findByAddressCityIgnoreCase("jaipur")));
        System.out.println("income >= 60000, highest first: " + namesInOrder(
                userRepository.findByMonthlyIncomeGreaterThanEqualOrderByMonthlyIncomeDesc(new BigDecimal("60000"))));

        Page<User> page = userRepository.searchByState("Rajasthan",
                PageRequest.of(0, 2, Sort.by("monthlyIncome").descending()));
        System.out.println("Rajasthan page 1: " + namesInOrder(page.getContent())
                + " (total " + page.getTotalElements() + ", pages " + page.getTotalPages() + ")");

        System.out.println("native income 50000-100000: " + sortedNames(
                userRepository.findIncomeBetweenNative(new BigDecimal("50000"), new BigDecimal("100000"))));
        System.out.println("=== end ===");
        context.close();
    }

    private List<String> namesInOrder(List<User> users) {
        return users.stream().map(User::getFullName).toList();
    }

    private List<String> sortedNames(List<User> users) {
        return users.stream().map(User::getFullName).sorted().toList();
    }
}