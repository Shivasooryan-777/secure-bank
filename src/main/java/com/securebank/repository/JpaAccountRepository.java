package com.securebank.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.securebank.model.Account;

public interface JpaAccountRepository extends JpaRepository<Account, Integer> {
    List<Account> findByCustomerNameIgnoreCase(String customerName);
    List<Account> findByBalanceGreaterThan(double balance);
}
