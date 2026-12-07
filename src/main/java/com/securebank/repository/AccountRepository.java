package com.securebank.repository;

import java.util.List;
import java.util.Optional;

import com.securebank.model.Account;

// The Interface: Defines the contract for data access.
// In Week 7, we will swap the implementation for a Database without changing this file.
public interface AccountRepository {
    Account save(Account account);
    Optional<Account> findById(int id);
    List<Account> findByCustomerName(String customerName);
    List<Account> findAll();
    void deleteById(int id);
}