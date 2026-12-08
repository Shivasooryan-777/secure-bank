package com.securebank.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.securebank.model.Account;

/**
 * Bridges the domain AccountRepository interface to Spring Data JPA
 * without changing any calling code in the service layer.
 */
@Repository
@Primary
public class JpaAccountRepositoryAdapter implements AccountRepository {

    private final JpaAccountRepository jpaAccountRepository;

    public JpaAccountRepositoryAdapter(JpaAccountRepository jpaAccountRepository) {
        this.jpaAccountRepository = jpaAccountRepository;
    }

    @Override
    public Account save(Account account) {
        return jpaAccountRepository.save(account);
    }

    @Override
    public Optional<Account> findById(int id) {
        return jpaAccountRepository.findById(id);
    }

    @Override
    public List<Account> findByCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            return List.of();
        }
        return jpaAccountRepository.findByCustomerNameIgnoreCase(customerName.trim());
    }

    @Override
    public List<Account> findAll() {
        return jpaAccountRepository.findAll();
    }

    @Override
    public void deleteById(int id) {
        jpaAccountRepository.deleteById(id);
    }
}
