package com.securebank.dto;

import java.time.LocalDateTime;

import com.securebank.model.Transaction;

public record TransactionDTO(
        String id,
        Transaction.Type type,
        double amount,
        int accountId,
        Integer relatedAccountId,
        LocalDateTime timestamp) {

    public static TransactionDTO fromEntity(Transaction tx) {
        return new TransactionDTO(
                tx.getId(),
                tx.getType(),
                tx.getAmount(),
                tx.getAccountId(),
                tx.getRelatedAccountId(),
                tx.getTimestamp());
    }
}
