package com.securebank.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.securebank.model.Account;

// The Implementation: Uses a HashMap for O(1) access, as required by Week 1 & 2 specs.
public class InMemoryAccountRepository implements AccountRepository {
    
    private final Map<Integer, Account> accounts = new HashMap<>();
    // Secondary index: customer name (normalized) -> list of account IDs
    private final Map<String, List<Integer>> customerNameIndex = new HashMap<>();
    private int nextId = 1; // Monotonic counter to prevent ID reuse after closure

    @Override
    public Account save(Account account) {
        boolean isNew = account.getId() == 0;
        if (isNew) {
            // New account: Assign a unique, never-reused ID
            account.setId(nextId++);
        }
        accounts.put(account.getId(), account);

        if (isNew && account.getCustomerName() != null) {
            String key = normalizeName(account.getCustomerName());
            customerNameIndex.computeIfAbsent(key, k -> new ArrayList<>()).add(account.getId());
        }
        return account;
    }

    @Override
    public Optional<Account> findById(int id) {
        // Rule #3: Never return raw null. Wrap in Optional.
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public List<Account> findByCustomerName(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> ids = customerNameIndex.getOrDefault(normalizeName(customerName), Collections.emptyList());
        List<Account> result = new ArrayList<>(ids.size());
        for (int id : ids) {
            Account account = accounts.get(id);
            if (account != null) {
                result.add(account);
            }
        }
        return result;
    }

    @Override
    public List<Account> findAll() {
        return new ArrayList<>(accounts.values());
    }

    @Override
    public void deleteById(int id) {
        Account removed = accounts.remove(id);
        if (removed != null && removed.getCustomerName() != null) {
            String key = normalizeName(removed.getCustomerName());
            List<Integer> ids = customerNameIndex.get(key);
            if (ids != null) {
                ids.remove(Integer.valueOf(id));
                if (ids.isEmpty()) {
                    customerNameIndex.remove(key);
                }
            }
        }
    }

    private String normalizeName(String name) {
        return name.trim().toLowerCase();
    }
}