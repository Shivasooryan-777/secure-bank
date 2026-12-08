package com.securebank.service;

import java.util.List;

import com.securebank.model.Account;
import com.securebank.model.Transaction;

// The Interface: Defines the business capabilities of the bank.
public interface AccountService {
    Account createAccount(String customerName);
    Account getAccountById(int accountId);
    Account updateCustomerName(int accountId, String customerName);
    void deposit(int accountId, double amount);
    void withdraw(int accountId, double amount);
    void transfer(int fromAccountId, int toAccountId, double amount);
    Transaction reverseLastTransaction(int accountId);
    List<Account> findAccountsByCustomerName(String customerName);
    double getBalance(int accountId);
    double getTotalSystemBalance();
    void closeAccount(int accountId);
}