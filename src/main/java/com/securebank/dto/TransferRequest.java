package com.securebank.dto;

import jakarta.validation.constraints.Positive;

public record TransferRequest(
        @Positive(message = "Source account ID must be positive")
        int fromAccountId,
        @Positive(message = "Target account ID must be positive")
        int toAccountId,
        @Positive(message = "Transfer amount must be greater than zero")
        double amount) {
}
