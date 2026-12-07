package com.securebank.dto;

import com.securebank.model.Account;

/**
 * Data Transfer Object for Account.
 * Hides internal entity state (like transaction internals or future password hashes)
 * from external callers and presentation layers.
 */
public class AccountDTO {
    private int id;
    private String customerName;
    private double balance;

    public AccountDTO() {
    }

    public AccountDTO(int id, String customerName, double balance) {
        this.id = id;
        this.customerName = customerName;
        this.balance = balance;
    }

    public static AccountDTO fromEntity(Account account) {
        return new AccountDTO(account.getId(), account.getCustomerName(), account.getBalance());
    }

    public int getId() { return id; }
    public String getCustomerName() { return customerName; }
    public double getBalance() { return balance; }

    public void setId(int id) { this.id = id; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString() {
        return String.format("AccountDTO{id=%d, customerName='%s', balance=%.2f}", id, customerName, balance);
    }
}
