package com.securebank.exception;

public class InvalidAmountException extends RuntimeException {
    public InvalidAmountException(double amount) {
        super("Transaction amount must be greater than zero. Provided: " + amount);
    }
}