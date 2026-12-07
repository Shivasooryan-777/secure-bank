package com.securebank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Account {
    private int id;
    private String customerName;
    private double balance;
    private final List<Transaction> transactions = new ArrayList<>();
    private final NavigableMap<TransactionKey, Transaction> transactionTree = new TreeMap<>();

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