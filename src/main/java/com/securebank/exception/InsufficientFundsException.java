package com.securebank.exception;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(double requested, double available) {
        super(String.format("Insufficient funds. Requested: %.2f, Available: %.2f", requested, available));
    }
}