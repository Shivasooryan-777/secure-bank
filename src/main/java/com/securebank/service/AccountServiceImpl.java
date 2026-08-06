package com.securebank.service;

import com.securebank.exception.AccountNotFoundException;
import com.securebank.exception.InsufficientFundsException;
import com.securebank.exception.InvalidAmountException;
import com.securebank.model.Account;
import com.securebank.repository.AccountRepository;

public class AccountServiceImpl implements AccountService {
    
    private final AccountRepository accountRepository;

    // Rule #1: Constructor injection only. No field injection.
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Account createAccount(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }
        Account newAccount = new Account(customerName, 0.0);
        return accountRepository.save(newAccount);
    }

    @Override
    public void deposit(int accountId, double amount) {
        validateAmount(amount);
        Account account = getAccountOrThrow(accountId);
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);
    }

    @Override
    public void withdraw(int accountId, double amount) {
        validateAmount(amount);
        Account account = getAccountOrThrow(accountId);
        
        // Rule #2: Business logic lives here, not in the UI.
        if (account.getBalance() < amount) {
            throw new InsufficientFundsException(amount, account.getBalance());
        }
        
        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);
    }

    @Override
    public double getBalance(int accountId) {
        return getAccountOrThrow(accountId).getBalance();
    }

    @Override
    public void closeAccount(int accountId) {
        getAccountOrThrow(accountId); // Ensure it exists before closing
        accountRepository.deleteById(accountId);
    }

    // Helper method to enforce Rule #3: Never return raw null.
    private Account getAccountOrThrow(int accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    // Helper method to enforce the "Common Trap" avoidance for Week 1.
    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException(amount);
        }
    }
}