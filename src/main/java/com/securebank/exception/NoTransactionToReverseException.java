package com.securebank.exception;

public class NoTransactionToReverseException extends RuntimeException {
    public NoTransactionToReverseException(int accountId) {
        super("No transactions found to reverse for account ID: " + accountId);
    }
}
