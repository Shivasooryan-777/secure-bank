package com.securebank;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import com.securebank.model.Account;
import com.securebank.repository.JpaAccountRepository;
import com.securebank.service.AccountService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:week7test;DB_CLOSE_DELAY=-1")
class JpaPersistenceWeek7Test {

    @Autowired
    private AccountService accountService;

    @Autowired
    private JpaAccountRepository jpaAccountRepository;

    @Test
    void derivedQueriesAndTransactionPersistenceWork() {
        Account alice = accountService.createAccount("Alice");
        Account bob = accountService.createAccount("Bob");

        accountService.deposit(alice.getId(), 15000.0);
        accountService.deposit(bob.getId(), 5000.0);

        List<Account> highBalance = jpaAccountRepository.findByBalanceGreaterThan(10000.0);
        assertTrue(highBalance.stream().anyMatch(a -> a.getId() == alice.getId()));
        assertTrue(highBalance.stream().noneMatch(a -> a.getId() == bob.getId()));

        List<Account> aliceAccounts = jpaAccountRepository.findByCustomerNameIgnoreCase("alice");
        assertTrue(aliceAccounts.stream().anyMatch(a -> a.getId() == alice.getId()));

        Account reloaded = accountService.getAccountById(alice.getId());
        assertEquals(1, reloaded.getTransactions().size());
        assertEquals(15000.0, reloaded.getBalance(), 0.001);
    }
}
