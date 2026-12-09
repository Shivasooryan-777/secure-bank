package com.securebank.dto;

import jakarta.validation.constraints.Positive;

public record AmountRequest(
        @Positive(message = "Amount must be greater than zero")
        double amount) {
}
