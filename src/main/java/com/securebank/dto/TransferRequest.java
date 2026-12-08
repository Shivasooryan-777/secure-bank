package com.securebank.dto;

public record TransferRequest(int fromAccountId, int toAccountId, double amount) {
}
