package com.securebank.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(int id) {
        super("Account not found with ID: " + id);
    }
}