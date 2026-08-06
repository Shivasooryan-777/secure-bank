package com.securebank.service;

import com.securebank.model.Account;

// The Interface: Defines the business capabilities of the bank.
public interface AccountService {
    Account createAccount(String customerName);
    void deposit(int accountId, double amount);
    void withdraw(int accountId, double amount);
    double getBalance(int accountId);
    void closeAccount(int accountId);
}