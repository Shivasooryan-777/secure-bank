package com.securebank.repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import com.securebank.model.Account;

// The Implementation: Uses a HashMap for O(1) access, as required by Week 1 specs.
public class InMemoryAccountRepository implements AccountRepository {
    
    private final Map<Integer, Account> accounts = new HashMap<>();
    private int nextId = 1; // Monotonic counter to prevent ID reuse after closure

    @Override
    public Account save(Account account) {
        if (account.getId() == 0) {
            // New account: Assign a unique, never-reused ID
            account.setId(nextId++);
        }
        accounts.put(account.getId(), account);
        return account;
    }

    @Override
    public Optional<Account> findById(int id) {
        // Rule #3: Never return raw null. Wrap in Optional.
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public void deleteById(int id) {
        accounts.remove(id);
    }
}