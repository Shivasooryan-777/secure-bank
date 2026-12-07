package com.securebank.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    public enum Type {
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER_IN,
        TRANSFER_OUT
    }

    private String id;
    private Type type;
    private double amount;
    private int accountId;
    private Integer relatedAccountId;
    private LocalDateTime timestamp;

    // No-arg constructor for Jackson compatibility in Week 4
    public Transaction() {
    }

    public Transaction(Type type, double amount, int accountId, Integer relatedAccountId) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.amount = amount;
        this.accountId = accountId;
        this.relatedAccountId = relatedAccountId;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() { return id; }
    public Type getType() { return type; }
    public double getAmount() { return amount; }
    public int getAccountId() { return accountId; }
    public Integer getRelatedAccountId() { return relatedAccountId; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        String related = relatedAccountId != null ? ", relatedAccountId=" + relatedAccountId : "";
        return String.format("Transaction{id='%s', type=%s, amount=%.2f, accountId=%d%s, time=%s}",
                id, type, amount, accountId, related, timestamp);
    }
}
