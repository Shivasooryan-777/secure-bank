package com.securebank.model;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions")
public class Transaction {
    public enum Type {
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER_IN,
        TRANSFER_OUT
    }

    private static final AtomicLong SEQUENCE_GENERATOR = new AtomicLong(0);

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(nullable = false)
    private double amount;

    @Column(name = "account_ref_id", nullable = false)
    private int accountId;

    @Column(name = "related_account_id")
    private Integer relatedAccountId;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private long sequence;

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
        this.sequence = SEQUENCE_GENERATOR.incrementAndGet();
    }

    public String getId() { return id; }
    public Type getType() { return type; }
    public double getAmount() { return amount; }
    public int getAccountId() { return accountId; }
    public Integer getRelatedAccountId() { return relatedAccountId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public long getSequence() { return sequence; }

    public void setId(String id) { this.id = id; }
    public void setType(Type type) { this.type = type; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public void setRelatedAccountId(Integer relatedAccountId) { this.relatedAccountId = relatedAccountId; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public void setSequence(long sequence) { this.sequence = sequence; }

    public TransactionKey toKey() {
        return new TransactionKey(timestamp, sequence);
    }

    public static void syncSequenceGenerator(long minSequence) {
        SEQUENCE_GENERATOR.updateAndGet(current -> Math.max(current, minSequence));
    }

    @Override
    public String toString() {
        String related = relatedAccountId != null ? ", relatedAccountId=" + relatedAccountId : "";
        return String.format("Transaction{id='%s', type=%s, amount=%.2f, accountId=%d%s, time=%s}",
                id, type, amount, accountId, related, timestamp);
    }
}
