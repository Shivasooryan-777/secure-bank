package com.securebank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(nullable = false)
    private double balance;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "account_id", nullable = false)
    @OrderColumn(name = "tx_order")
    private List<Transaction> transactions = new ArrayList<>();

    @Transient
    private final NavigableMap<TransactionKey, Transaction> transactionTree = new TreeMap<>();

    @PostLoad
    private void rebuildTransactionTree() {
        transactionTree.clear();
        for (Transaction tx : transactions) {
            transactionTree.put(tx.toKey(), tx);
        }
    }

    public Account() {
    }

    public Account(String customerName, double balance) {
        this.customerName = customerName;
        this.balance = balance;
    }

    // Getters
    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public double getBalance() { return balance; }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    @JsonIgnore
    public NavigableMap<TransactionKey, Transaction> getTransactionTree() {
        return Collections.unmodifiableNavigableMap(transactionTree);
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions.clear();
        this.transactionTree.clear();
        if (transactions != null) {
            for (Transaction tx : transactions) {
                addTransaction(tx);
            }
        }
    }

    public void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
        this.transactionTree.put(transaction.toKey(), transaction);
    }

    public Transaction removeLastTransaction() {
        if (transactions.isEmpty()) {
            return null;
        }
        Transaction removed = transactions.remove(transactions.size() - 1);
        transactionTree.remove(removed.toKey());
        return removed;
    }

    // Setter for balance (only used by Service layer later)
    public void setBalance(double balance) { this.balance = balance; }

    // Setter for ID (only used by Repository layer later)
    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return String.format("Account{id=%d, name='%s', balance=%.2f}", id, customerName, balance);
    }
}