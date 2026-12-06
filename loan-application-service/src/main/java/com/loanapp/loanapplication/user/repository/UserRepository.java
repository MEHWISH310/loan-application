package com.loanapp.loanapplication.user.repository;

import com.loanapp.loanapplication.user.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByAddressCityIgnoreCase(String city);

    List<User> findByMonthlyIncomeGreaterThanEqualOrderByMonthlyIncomeDesc(BigDecimal income);

    @Query("select u from User u where u.address.state = :state")
    Page<User> searchByState(@Param("state") String state, Pageable pageable);

    @Query(value = "select * from users where monthly_income between :min and :max", nativeQuery = true)
    List<User> findIncomeBetweenNative(@Param("min") BigDecimal min, @Param("max") BigDecimal max);
}