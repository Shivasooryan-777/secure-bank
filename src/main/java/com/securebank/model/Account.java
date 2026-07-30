package com.securebank.model;

public class Account {
    private int id;
    private String customerName;
    private double balance;

    public Account(String customerName, double balance) {
        this.customerName = customerName;
        this.balance = balance;
    }

    // Getters
    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public double getBalance() { return balance; }

    // Setter for balance (only used by Service layer later)
    public void setBalance(double balance) { this.balance = balance; }

    // Setter for ID (only used by Repository layer later)
    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return String.format("Account{id=%d, name='%s', balance=%.2f}", id, customerName, balance);
    }
}